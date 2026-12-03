package com.example.capebe.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.capebe.ui.components.EmptyState
import com.example.capebe.ui.components.Footer
import com.example.capebe.ui.components.Header
import com.example.capebe.ui.components.InfoLine
import com.example.capebe.ui.components.PrimaryButton
import com.example.capebe.ui.components.RefreshAction
import com.example.capebe.ui.components.ScreenContent
import com.example.capebe.ui.components.ScreenTitle
import com.example.capebe.ui.components.SectionCard
import com.example.capebe.ui.components.SectionHeader
import com.example.capebe.ui.components.TagBadge
import com.example.capebe.ui.theme.ErrorContainer
import com.example.capebe.ui.theme.SuccessContainer
import com.example.capebe.ui.theme.SuccessGreen
import com.example.capebe.ui.viewmodel.GestionPasajerosViewModel


@Composable
fun PasajerosScreen(
    onNavigateToRegistroPasajero: () -> Unit,
    onNavigateToOperador: () -> Unit,
    viewModel: GestionPasajerosViewModel = viewModel()
) {
    val context = LocalContext.current

    Scaffold(
        topBar = {
            Header(title = "PASAJEROS", onBack = onNavigateToOperador)
        },
        bottomBar = {
            Footer()
        }
    ) { innerPadding ->

        ScreenContent(innerPadding) {

            ScreenTitle(
                title = "Pasajeros",
                subtitle = "Registra pasajeros y revisa el estado de su consentimiento."
            )

            PrimaryButton(
                text = "Registrar Pasajero",
                icon = Icons.Filled.Add,
                onClick = {
                    onNavigateToRegistroPasajero()
                }
            )

            SectionHeader(
                title = "Pasajeros registrados",
                subtitle = if (viewModel.consultaRealizada)
                    "Total: ${viewModel.pasajeros.size}" else null,
                action = {
                    RefreshAction(
                        onClick = {
                            viewModel.cargarPasajeros(context)
                        },
                        text = if (viewModel.consultaRealizada) "Actualizar" else "Cargar"
                    )
                }
            )

            if (!viewModel.consultaRealizada) {

                EmptyState("Carga los pasajeros para ver el listado.")

            } else if (viewModel.pasajeros.isEmpty()) {

                EmptyState("No hay pasajeros registrados.")

            } else {

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    for (pasajero in viewModel.pasajeros) {

                        val firmado = pasajero.estadoConsentimiento == "Firmado"

                        SectionCard(
                            title = pasajero.nombreCompleto,
                            subtitle = "Cédula: ${pasajero.cedulaIdentidad}"
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                InfoLine("Categoría", pasajero.categoria)
                                InfoLine("Peso verificado", "${pasajero.peso} kg")
                            }
                            TagBadge(
                                text = "Consentimiento: ${pasajero.estadoConsentimiento}",
                                containerColor = if (firmado) SuccessContainer else ErrorContainer,
                                contentColor = if (firmado) SuccessGreen
                                else MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}
