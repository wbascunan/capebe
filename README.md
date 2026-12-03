# CAPEBE

Aplicación móvil Android para la gestión operacional de vuelos recreativos en terreno, desarrollada para la asignatura **DSY1105 – Desarrollo de Aplicaciones Móviles**.

CAPEBE centraliza el registro de pasajeros, consentimientos firmados, vuelos, asignaciones y evidencia fotográfica. Los datos se guardan en microservicios Spring Boot desplegados en Render, por lo que todos los dispositivos que usan la app ven la misma información y se actualizan automáticamente.

## Integrantes

| Integrante | Usuario en GitHub |
|---|---|
| Williams Bascuñán | `wbascunan` |
| Fabián Vera | `f2bi4n87` |
| Bikenson Fenelus | `bikensonfenelus2006-alt` |

## Planificación

Tablero de Trello del proyecto: [CAPEBE – Evaluación 2](https://trello.com/invite/b/6ad021a9aa3bac9789330cca/ATTI8075c0a9c4231c18b59f2db6f6b1f7a07A7F491A/capebe-evaluacion-2)

## Funcionalidades

### Usuarios y roles
- Registro e inicio de sesión con validación de formularios.
- Dos tipos de cuenta:
  - **Colaborador:** acceso completo al panel operacional.
  - **Invitado:** consulta de vuelos y opción de compartir un vuelo con otras apps (WhatsApp, correo, etc.), sin registrar operaciones.

### Pasajeros
- Registro de cédula, nombre completo, categoría (Socio Club o Socio Bienestar BancoEstado) y peso verificado.
- Consentimiento digital con firma manuscrita táctil, obligatoria para completar el registro.
- Listado de pasajeros con el estado del consentimiento (Pendiente o Firmado).
- Edición de los datos de un pasajero, conservando su firma.
- Eliminación de un pasajero con confirmación; también se quita de su vuelo asignado.

### Vuelos
- Registro de matrícula, modelo, piloto al mando y número de tripulantes.
- Lecturas inicial y final del horómetro, con cálculo automático del tiempo de vuelo en horas y minutos.
- Listado de vuelos registrados.

### Asignación de pasajeros
- Selección de pasajero y vuelo; solo se muestran pasajeros sin vuelo asignado.
- Prevención de asignaciones duplicadas, validada también en el servidor.

### Evidencia operacional
- Fotografía con la cámara del dispositivo o selección desde la galería.
- Previsualización, reemplazo y eliminación de la evidencia.

### Panel operacional
- Total de pasajeros, consentimientos firmados, vuelos y asignaciones.

### Clima en terreno (API externa)
- Temperatura, viento, ráfagas y estado del cielo actuales en el lugar de operación (Santiago, Valparaíso, Concepción, La Serena o Puerto Montt).
- Indicación referencial de condiciones para volar: favorables, con precaución o no recomendado, según viento, ráfagas y tormentas.

### Sincronización entre dispositivos
- Pasajeros, vuelos y asignaciones se guardan en el servidor y se comparten entre todos los dispositivos.
- Las pantallas se actualizan solas cada 5 segundos mientras están abiertas; la actualización se pausa con la app en segundo plano.

## Endpoints usados

### Propios (microservicios Spring Boot en Render)

**Pasajeros** — `https://capebe-pasajeros.onrender.com`

| Método | Ruta | Uso |
|---|---|---|
| GET | `/api/pasajeros` | Listar pasajeros |
| GET | `/api/pasajeros/{id}` | Obtener un pasajero |
| POST | `/api/pasajeros` | Registrar un pasajero (con firma) |
| PUT | `/api/pasajeros/{id}` | Editar un pasajero |
| DELETE | `/api/pasajeros/{id}` | Eliminar un pasajero |

**Vuelos** — `https://capebe-vuelos-fhj2.onrender.com`

| Método | Ruta | Uso |
|---|---|---|
| GET | `/api/vuelos` | Listar vuelos |
| GET | `/api/vuelos/{id}` | Obtener un vuelo |
| POST | `/api/vuelos` | Registrar un vuelo (el servidor calcula las horas consumidas) |

**Asignaciones** — `https://capebe-asignaciones.onrender.com`

| Método | Ruta | Uso |
|---|---|---|
| GET | `/api/asignaciones` | Listar asignaciones |
| GET | `/api/asignaciones/{id}` | Obtener una asignación |
| POST | `/api/asignaciones` | Asignar un pasajero a un vuelo |
| DELETE | `/api/asignaciones/pasajero/{pasajeroId}` | Quitar las asignaciones de un pasajero eliminado |

> Render (plan gratuito) suspende los servicios tras unos 15 minutos sin uso. La primera consulta después de eso puede tardar hasta un minuto; la app reintenta sola.

### Externos

**Open-Meteo** — `https://api.open-meteo.com` (sin clave de acceso)

| Método | Ruta | Uso |
|---|---|---|
| GET | `/v1/forecast?latitude=…&longitude=…&current=temperature_2m,wind_speed_10m,wind_gusts_10m,wind_direction_10m,weather_code&timezone=auto` | Clima actual del lugar de operación |

Se consume con Retrofit en un cliente propio (`RetrofitClima`), con su repositorio (`ClimaRepository`), ViewModel (`ClimaViewModel`) y pantalla (`ClimaScreen`), separado de los datos de los microservicios.

Además, la app usa recursos nativos del dispositivo: cámara, selector de imágenes del sistema, menú de compartir de Android y pantalla táctil para la firma.

## Arquitectura y tecnologías

**App móvil:** Kotlin, Jetpack Compose, Material Design 3, MVVM con repositorios, Navigation Compose, corrutinas, Retrofit + Gson + OkHttp (microservicios y API externa) y Room/SQLite (cuentas de usuario locales).

Organización del código (`app/src/main/java/com/example/capebe`):

- `data/api`: clientes Retrofit de los microservicios y de la API externa de clima.
- `data/repository`: repositorios; los ViewModels acceden a los datos solo a través de ellos.
- `data/local` y `data/database`: Room para las cuentas de usuario.
- `model`: modelos de datos de la app y de la API.
- `ui/screen`: pantallas.
- `ui/components`: componentes reutilizables.
- `ui/viewmodel`: estado y lógica de cada pantalla.
- `ui/navigation`: navegación.
- `ui/theme`: colores, tipografía (Poppins e Inter) y formas.

**Microservicios:** Java 21, Spring Boot, Spring Data JPA, PostgreSQL, JUnit + Mockito y Docker. Desplegados en Render.

## Código fuente

| Componente | Repositorio |
|---|---|
| App móvil (Android) | https://github.com/wbascunan/capebe |
| Microservicios (Spring Boot) | https://github.com/wbascunan/capebe-backend |

El repositorio de microservicios contiene `pasajeros-service`, `vuelos-service` y `asignaciones-service`, más un `docker-compose.yml` con las bases de datos PostgreSQL para desarrollo local.

## Instrucciones para ejecutar el proyecto

### App móvil

1. Clonar el repositorio: `git clone https://github.com/wbascunan/capebe.git`
2. Abrir la carpeta en Android Studio y esperar la sincronización de Gradle.
3. Ejecutar en un emulador o dispositivo con Android 6.0 (API 23) o superior.

La app ya apunta a los microservicios en Render. Para usar un backend local, cambiar las URL en `app/src/main/java/com/example/capebe/data/api/` (`ApiConfig.kt` y los archivos `Retrofit*.kt`).

### Microservicios (local)

Requisitos: Java 21 y Docker.

1. Clonar el repositorio: `git clone https://github.com/wbascunan/capebe-backend.git`
2. Definir la contraseña de las bases de datos locales: `export DB_PASSWORD=<contraseña>`
3. Levantar PostgreSQL: `docker compose up -d`
4. Iniciar cada servicio desde su carpeta: `./mvnw spring-boot:run`

| Servicio | Puerto local |
|---|---|
| pasajeros-service | 8081 |
| vuelos-service | 8082 |
| asignaciones-service | 8083 |

Pruebas unitarias: `./mvnw test` dentro de cada servicio.

### Pruebas unitarias de la app

Pruebas con **JUnit 4**, **MockK** y **kotlinx-coroutines-test** sobre los ViewModels y repositorios (`app/src/test`). Los repositorios se reemplazan por dobles de prueba (mocks), por lo que no se necesita conexión.

```bash
./gradlew :app:testDebugUnitTest
```

Cobertura con **Kover** (solo ViewModels y repositorios), con una regla que exige al menos 80 %:

```bash
./gradlew :app:koverVerifyDebug
```

```bash
./gradlew :app:koverHtmlReportDebug
```

El reporte queda en `app/build/reports/kover/htmlDebug/index.html`. Resultado actual: 95 pruebas, 99,6 % de líneas y 83,6 % de ramas cubiertas.

### Instalar el APK

1. Copiar el APK firmado al teléfono.
2. Permitir la instalación desde orígenes desconocidos cuando Android lo solicite.
3. Cada teléfono necesita registrar su propia cuenta: las cuentas de usuario se guardan en el dispositivo. Pasajeros, vuelos y asignaciones sí se comparten.

## APK firmado y archivo .jks

- **APK firmado:** `app/release/Capebe.apk` (versión 1.0), firmado con APK Signature Scheme v2.
- **Archivo .jks:** `keystore/mykeyApp.jks` (alias `key0`).
- **Configuración de firma:** `app/build.gradle.kts` (`signingConfigs.release`). Las contraseñas se leen de `keystore.properties` en la raíz del proyecto; la plantilla está en `keystore.properties.example`.

Para generar el APK firmado:

1. Copiar `keystore.properties.example` como `keystore.properties` y completar `storePassword` y `keyPassword`.
2. Ejecutar `./gradlew :app:assembleRelease`.
3. El APK queda en `app/build/outputs/apk/release/app-release.apk`.

También se puede generar desde Android Studio: **Build → Generate Signed App Bundle / APK**, eligiendo `keystore/mykeyApp.jks`.

## Evidencia de trabajo colaborativo

Aportes destacados:

- **Williams Bascuñán:** estructura base de la app, persistencia, pasajeros, consentimiento con firma, vuelos, asignaciones, cámara, integración con Retrofit, microservicios y despliegue en Render.
- **Fabián Vera:** roles de usuario Invitado y Colaborador (`1c8af56`, `8876161`); inicio del backend Spring Boot y entidad Pasajero (`15db98c`).
- **Bikenson Fenelus:** función para compartir la información de un vuelo desde la vista de invitado (`7cdb980`).

## Validaciones

- Campos obligatorios, confirmación de contraseña, correo ya registrado y credenciales incorrectas.
- Peso mayor que 0 kg y número de tripulantes mayor que 0.
- Horómetro final mayor que el inicial.
- Firma obligatoria para registrar al pasajero.
- Selección obligatoria de pasajero y vuelo; un pasajero no puede tener dos vuelos asignados.

## Flujo principal

```text
Inicio
   ↓
Login / Registro
   ↓
Panel operacional (resumen)
   ├── Pasajeros
   │     ├── Ver pasajeros  →  Editar / Eliminar
   │     └── Registrar pasajero  →  Consentimiento y firma
   │
   └── Vuelos
         ├── Ver vuelos
         ├── Registrar vuelo
         ├── Asignar pasajero
         ├── Evidencia
         └── Clima en terreno
```
