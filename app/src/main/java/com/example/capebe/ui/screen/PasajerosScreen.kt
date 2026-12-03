package com.example.capebe.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import com.example.capebe.ui.components.Footer
import com.example.capebe.ui.components.Header
import com.example.capebe.ui.components.MenuTile
import com.example.capebe.ui.components.ScreenContent
import com.example.capebe.ui.components.ScreenTitle

// Menu de pasajeros: elegir entre ver el listado o registrar uno nuevo.
@Composable
fun PasajerosScreen(
    onNavigateToListaPasajeros: () -> Unit,
    onNavigateToRegistroPasajero: () -> Unit,
    onVolver: () -> Unit
) {
    Scaffold(
        topBar = { Header(title = "PASAJEROS", onBack = onVolver) },
        bottomBar = { Footer() }
    ) { innerPadding ->

        ScreenContent(innerPadding) {

            ScreenTitle(
                title = "Pasajeros",
                subtitle = "¿Qué quieres hacer?"
            )

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                MenuTile(
                    icon = Icons.AutoMirrored.Filled.List,
                    title = "Ver pasajeros",
                    subtitle = "Consultar, editar o eliminar",
                    onClick = onNavigateToListaPasajeros
                )
                MenuTile(
                    icon = Icons.Filled.Add,
                    title = "Registrar pasajero",
                    subtitle = "Datos y firma de consentimiento",
                    onClick = onNavigateToRegistroPasajero
                )
            }
        }
    }
}
