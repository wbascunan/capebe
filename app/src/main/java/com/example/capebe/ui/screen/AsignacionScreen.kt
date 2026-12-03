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

            SectionHeader(
                title = "Datos disponibles",
                action = {
                    RefreshAction(
                        onClick = {
                            viewModel.cargarDatos(context)
                        },
                        text = if (viewModel.datosCargados) "Actualizar" else "Cargar"
                    )
                }
            )

            if (!viewModel.datosCargados) {
                EmptyState("Carga los pasajeros y vuelos para comenzar.")
            }

            if (viewModel.datosCargados) {

                SectionCard(
                    title = "1. Selecciona un pasajero",
                    subtitle = "Elige quién participará en el vuelo."
                ) {
                    if (viewModel.pasajeros.isEmpty()) {
                        EmptyState("No hay pasajeros registrados.")
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            for (pasajero in viewModel.pasajeros) {
                                SelectableOption(
                                    title = pasajero.nombreCompleto,
                                    selected = state.pasajeroId == pasajero.id,
                                    onClick = {
                                        viewModel.seleccionarPasajero(
                                            pasajero.id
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
                                SelectableOption(
                                    title = "${vuelo.matricula} · ${vuelo.modelo}",
                                    subtitle = "Piloto: ${vuelo.piloto}",
                                    selected = state.vueloId == vuelo.id,
                                    onClick = {
                                        viewModel.seleccionarVuelo(
                                            vuelo.id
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
                text = "Confirmar Asignación",
                icon = Icons.Filled.Check,
                onClick = {

                    viewModel.registrarAsignacion(context) {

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
