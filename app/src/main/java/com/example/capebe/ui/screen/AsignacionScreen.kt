package com.example.capebe.ui.screen

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.capebe.ui.components.AutoRefresh
import com.example.capebe.ui.components.EmptyState
import com.example.capebe.ui.components.Footer
import com.example.capebe.ui.components.Header
import com.example.capebe.ui.components.InfoLine
import com.example.capebe.ui.components.MessageBanner
import com.example.capebe.ui.components.MessageType
import com.example.capebe.ui.components.PrimaryButton
import com.example.capebe.ui.components.RefreshAction
import com.example.capebe.ui.components.ScreenContent
import com.example.capebe.ui.components.ScreenTitle
import com.example.capebe.ui.components.SectionCard
import com.example.capebe.ui.components.SectionHeader
import com.example.capebe.ui.components.SelectableOption
import com.example.capebe.ui.viewmodel.AsignacionViewModel

@Composable
fun AsignacionScreen(
    onNavigateToVuelos: () -> Unit,
    viewModel: AsignacionViewModel = viewModel()
) {
    val context = LocalContext.current

    // Datos compartidos en Render, refrescados cada 5 s.
    AutoRefresh { viewModel.cargarDatos() }

    val state = viewModel.uiState

    val pasajeroSeleccionado =
        viewModel.pasajeros.find {
            it.id == state.pasajeroId
        }

    val vueloSeleccionado =
        viewModel.vuelos.find {
            it.id == state.vueloId
        }

    Scaffold(
        topBar = {
            Header(title = "ASIGNAR PASAJERO", onBack = onNavigateToVuelos)
        },
        bottomBar = {
            Footer()
        }
    ) { innerPadding ->

        ScreenContent(innerPadding) {

            ScreenTitle(
                title = "Asignación de vuelo",
                subtitle = "Selecciona el pasajero y el vuelo al que será asignado."
            )

            viewModel.errorConexion?.let {
                MessageBanner(text = it, type = MessageType.Error)
            }

            if (!viewModel.datosCargados) {
                EmptyState("Cargando pasajeros y vuelos...")
            }

            if (viewModel.datosCargados) {

                SectionCard(
                    title = "1. Selecciona un pasajero",
                    subtitle = "Solo se muestran pasajeros sin vuelo asignado."
                ) {
                    if (viewModel.pasajeros.isEmpty()) {
                        EmptyState("No hay pasajeros pendientes de asignación.")
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            for (pasajero in viewModel.pasajeros) {
                                val pasajeroId = pasajero.id ?: continue
                                SelectableOption(
                                    title = pasajero.nombreCompleto,
                                    subtitle = "Cédula: ${pasajero.cedulaIdentidad}",
                                    selected = state.pasajeroId == pasajeroId,
                                    onClick = {
                                        viewModel.seleccionarPasajero(
                                            pasajeroId
                                        )
                                    }
                                )
                            }
                        }
                    }
                }

                SectionCard(
                    title = "2. Selecciona un vuelo",
                    subtitle = "Elige la aeronave y operación correspondiente."
                ) {
                    if (viewModel.vuelos.isEmpty()) {
                        EmptyState("No hay vuelos registrados.")
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            for (vuelo in viewModel.vuelos) {
                                val vueloId = vuelo.id ?: continue
                                SelectableOption(
                                    title = "${vuelo.matricula} · ${vuelo.modelo}",
                                    subtitle = "Piloto: ${vuelo.piloto}",
                                    selected = state.vueloId == vueloId,
                                    onClick = {
                                        viewModel.seleccionarVuelo(
                                            vueloId
                                        )
                                    }
                                )
                            }
                        }
                    }
                }
            }

            if (
                pasajeroSeleccionado != null ||
                vueloSeleccionado != null
            ) {
                SectionCard(title = "Resumen de la asignación") {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        if (pasajeroSeleccionado != null) {
                            InfoLine("Pasajero", pasajeroSeleccionado.nombreCompleto)
                        }
                        if (vueloSeleccionado != null) {
                            InfoLine(
                                "Vuelo",
                                "${vueloSeleccionado.matricula} · ${vueloSeleccionado.modelo}"
                            )
                            InfoLine("Piloto", vueloSeleccionado.piloto)
                        }
                    }
                }
            }

            if (state.errorMessage != null) {
                MessageBanner(
                    text = state.errorMessage,
                    type = MessageType.Error
                )
            }

            PrimaryButton(
                text = if (viewModel.guardando) "Guardando..." else "Confirmar Asignación",
                icon = Icons.Filled.Check,
                enabled = !viewModel.guardando,
                onClick = {

                    viewModel.registrarAsignacion {

                        Toast.makeText(
                            context,
                            "Pasajero asignado correctamente.",
                            Toast.LENGTH_SHORT
                        ).show()

                        onNavigateToVuelos()
                    }
                }
            )
        }
    }
}
