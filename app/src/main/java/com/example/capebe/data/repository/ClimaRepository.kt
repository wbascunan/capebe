package com.example.capebe.data.repository

import com.example.capebe.data.api.ClimaApi
import com.example.capebe.data.api.RetrofitClima
import com.example.capebe.model.Clima
import com.example.capebe.model.CondicionVuelo
import com.example.capebe.model.Ubicacion

// Clima actual desde la API externa Open-Meteo. Es independiente de los
// datos propios (pasajeros, vuelos y asignaciones).
class ClimaRepository(
    private val api: ClimaApi = RetrofitClima.api
) {

    suspend fun obtenerClima(ubicacion: Ubicacion): Clima {
        val actual = api.climaActual(ubicacion.latitud, ubicacion.longitud).current
            ?: throw IllegalStateException("Respuesta sin datos de clima")

        val viento = actual.viento ?: 0.0
        val rafagas = actual.rafagas ?: viento
        val codigo = actual.codigo ?: 0

        return Clima(
            ubicacion = ubicacion.nombre,
            hora = actual.time?.substringAfter('T') ?: "",
            temperatura = actual.temperatura ?: 0.0,
            viento = viento,
            rafagas = rafagas,
            direccionViento = direccionCardinal(actual.direccionViento ?: 0),
            descripcion = describir(codigo),
            condicion = evaluarCondicion(viento, rafagas, codigo)
        )
    }

    companion object {

        val UBICACIONES = listOf(
            Ubicacion("Santiago", -33.45, -70.66),
            Ubicacion("Valparaíso", -33.05, -71.62),
            Ubicacion("Concepción", -36.83, -73.05),
            Ubicacion("La Serena", -29.90, -71.25),
            Ubicacion("Puerto Montt", -41.47, -72.94)
        )

        // Criterio referencial para vuelos recreativos.
        fun evaluarCondicion(viento: Double, rafagas: Double, codigo: Int): CondicionVuelo =
            when {
                codigo >= 95 || viento >= 30 || rafagas >= 40 -> CondicionVuelo.NO_RECOMENDADO
                codigo in 61..86 || viento >= 20 || rafagas >= 30 -> CondicionVuelo.PRECAUCION
                else -> CondicionVuelo.FAVORABLE
            }

        fun direccionCardinal(grados: Int): String {
            val puntos = listOf("N", "NE", "E", "SE", "S", "SO", "O", "NO")
            val normalizado = ((grados % 360) + 360) % 360
            return puntos[((normalizado + 22) / 45) % 8]
        }

        // Codigos WMO usados por Open-Meteo.
        fun describir(codigo: Int): String = when (codigo) {
            0 -> "Despejado"
            1, 2 -> "Parcialmente nublado"
            3 -> "Nublado"
            45, 48 -> "Niebla"
            in 51..57 -> "Llovizna"
            in 61..67 -> "Lluvia"
            in 71..77 -> "Nieve"
            in 80..82 -> "Chubascos"
            85, 86 -> "Chubascos de nieve"
            in 95..99 -> "Tormenta eléctrica"
            else -> "Sin información"
        }
    }
}
