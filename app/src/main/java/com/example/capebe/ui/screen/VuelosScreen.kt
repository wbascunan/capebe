package com.example.capebe.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.example.capebe.ui.components.Footer
import com.example.capebe.ui.components.Header
import com.example.capebe.ui.components.MenuTile
import com.example.capebe.ui.components.ScreenContent
import com.example.capebe.ui.components.ScreenTitle

// Menu de vuelos: ver, registrar, asignar pasajeros y evidencia.
@Composable
fun VuelosScreen(
    onNavigateToListaVuelos: () -> Unit,
    onNavigateToRegistroVuelo: () -> Unit,
    onNavigateToAsignacion: () -> Unit,
    onNavigateToCamara: () -> Unit,
    onNavigateToClima: () -> Unit,
    onVolver: () -> Unit
) {
    Scaffold(
        topBar = { Header(title = "VUELOS", onBack = onVolver) },
        bottomBar = { Footer() }
    ) { innerPadding ->

        ScreenContent(innerPadding) {

            ScreenTitle(
                title = "Vuelos",
                subtitle = "¿Qué quieres hacer?"
            )

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                MenuTile(
                    icon = Icons.AutoMirrored.Filled.List,
                    title = "Ver vuelos",
                    subtitle = "Listado de vuelos registrados",
                    onClick = onNavigateToListaVuelos
                )
                MenuTile(
                    icon = Icons.Filled.Add,
                    title = "Registrar vuelo",
                    subtitle = "Aeronave, piloto y horómetro",
                    onClick = onNavigateToRegistroVuelo
                )
                MenuTile(
                    icon = Icons.Filled.Person,
                    title = "Asignar pasajero",
                    subtitle = "Agregar un pasajero a un vuelo",
                    onClick = onNavigateToAsignacion
                )
                MenuTile(
                    icon = Icons.Filled.Create,
                    title = "Evidencia",
                    subtitle = "Fotografía de la operación",
                    onClick = onNavigateToCamara
                )
                MenuTile(
                    icon = Icons.Filled.Star,
                    title = "Clima en terreno",
                    subtitle = "Viento y condiciones actuales",
                    onClick = onNavigateToClima
                )
            }
        }
    }
}
