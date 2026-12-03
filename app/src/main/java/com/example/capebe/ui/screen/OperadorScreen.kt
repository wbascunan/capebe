package com.example.capebe.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.capebe.ui.components.EmptyState
import com.example.capebe.ui.components.Footer
import com.example.capebe.ui.components.Header
import com.example.capebe.ui.components.MenuGridTile
import com.example.capebe.ui.components.MenuTile
import com.example.capebe.ui.components.RefreshAction
import com.example.capebe.ui.components.ScreenContent
import com.example.capebe.ui.components.SectionHeader
import com.example.capebe.ui.components.StatTile
import com.example.capebe.ui.components.TagBadge
import com.example.capebe.ui.theme.SuccessGreen
import com.example.capebe.ui.viewmodel.ResumenOperacionalViewModel

@Composable
fun OperadorScreen(
    onNavigateToPasajeros: () -> Unit,
    onNavigateToPasajerosApi: () -> Unit,
    onNavigateToVuelos: () -> Unit,
    onNavigateToVuelosApi: () -> Unit,
    onNavigateToAsignacionesApi: () -> Unit,
    onCerrarSesion: () -> Unit,
    nombreUsuario: String,
    viewModel: ResumenOperacionalViewModel = viewModel()
){
    val context = LocalContext.current

    Scaffold(
        topBar = {
            Header(title = "CAPEBE")
        },
        bottomBar = {
            Footer()
        }
    ) { innerPadding ->

        ScreenContent(innerPadding) {

            // Identificacion del usuario autenticado.
            WelcomeCard(
                nombreUsuario = nombreUsuario,
                rol = "COLABORADOR",
                descripcion = "Panel operacional de la jornada",
                onCerrarSesion = onCerrarSesion
            )

            // Resumen de la jornada.
            SectionHeader(
                title = "Resumen de la jornada",
                action = {
                    RefreshAction(
                        onClick = { viewModel.cargarResumen(context) },
                        text = if (viewModel.resumenCargado) "Actualizar" else "Cargar"
                    )
                }
            )

            if (viewModel.resumenCargado) {

                val todosFirmados =
                    viewModel.totalPasajeros > 0 &&
                            viewModel.consentimientosFirmados == viewModel.totalPasajeros

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatTile(
                            label = "Pasajeros registrados",
                            value = "${viewModel.totalPasajeros}",
                            modifier = Modifier.weight(1f)
                        )
                        StatTile(
                            label = "Consentimientos firmados",
                            value = "${viewModel.consentimientosFirmados}/${viewModel.totalPasajeros}",
                            valueColor = if (todosFirmados) SuccessGreen
                            else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        StatTile(
                            label = "Vuelos registrados",
                            value = "${viewModel.totalVuelos}",
                            modifier = Modifier.weight(1f)
                        )
                        StatTile(
                            label = "Asignaciones realizadas",
                            value = "${viewModel.totalAsignaciones}",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            } else {
                EmptyState("Carga el resumen para ver el estado actual de la operación.")
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Operación local en el dispositivo.
            SectionHeader(
                title = "Operación en terreno",
                subtitle = "Registros guardados en el dispositivo"
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MenuGridTile(
                    icon = Icons.Filled.Person,
                    title = "Pasajeros",
                    subtitle = "Registro y consentimiento",
                    onClick = onNavigateToPasajeros,
                    modifier = Modifier.weight(1f)
                )
                MenuGridTile(
                    icon = Icons.AutoMirrored.Filled.Send,
                    title = "Vuelos",
                    subtitle = "Vuelos, asignación y evidencia",
                    onClick = onNavigateToVuelos,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Datos en PostgreSQL mediante Retrofit.
            SectionHeader(
                title = "Base de datos central",
                subtitle = "Conectado a Spring Boot y PostgreSQL"
            )

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                MenuTile(
                    icon = Icons.Filled.AccountCircle,
                    title = "Pasajeros",
                    subtitle = "Registrar y consultar pasajeros",
                    onClick = onNavigateToPasajerosApi
                )
                MenuTile(
                    icon = Icons.Filled.Place,
                    title = "Vuelos",
                    subtitle = "Registrar y consultar vuelos",
                    onClick = onNavigateToVuelosApi
                )
                MenuTile(
                    icon = Icons.AutoMirrored.Filled.List,
                    title = "Asignaciones",
                    subtitle = "Asignar pasajeros a vuelos",
                    onClick = onNavigateToAsignacionesApi
                )
            }
        }
    }
}

// Tarjeta de bienvenida con nombre, rol y cierre de sesión.
@Composable
fun WelcomeCard(
    nombreUsuario: String,
    rol: String,
    descripcion: String,
    onCerrarSesion: () -> Unit
) {
    Surface(
        color = MaterialTheme.colorScheme.primary,
        contentColor = Color.White,
        shape = MaterialTheme.shapes.large,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(start = 18.dp, end = 8.dp, top = 16.dp, bottom = 8.dp)) {
            Row(verticalAlignment = Alignment.Top) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Hola, $nombreUsuario",
                        style = MaterialTheme.typography.titleLarge
                    )
                    Text(
                        text = descripcion,
                        style = MaterialTheme.typography.bodyMedium,
                        color = Color.White.copy(alpha = 0.8f)
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column(modifier = Modifier.padding(end = 10.dp)) {
                    TagBadge(
                        text = rol,
                        containerColor = Color.White.copy(alpha = 0.18f),
                        contentColor = Color.White
                    )
                }
            }

            // Cerrar sesion.
            TextButton(onClick = onCerrarSesion) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ExitToApp,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Cerrar sesión", color = Color.White)
            }
        }
    }
}
