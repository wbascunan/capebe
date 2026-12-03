package com.example.capebe.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Create
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.capebe.ui.components.EmptyState
import com.example.capebe.ui.components.Footer
import com.example.capebe.ui.components.Header
import com.example.capebe.ui.components.InfoLine
import com.example.capebe.ui.components.MenuGridTile
import com.example.capebe.ui.components.PrimaryButton
import com.example.capebe.ui.components.RefreshAction
import com.example.capebe.ui.components.ScreenContent
import com.example.capebe.ui.components.ScreenTitle
import com.example.capebe.ui.components.SectionCard
import com.example.capebe.ui.components.SectionHeader
import com.example.capebe.ui.viewmodel.GestionVuelosViewModel
import kotlin.math.roundToInt

@Composable
fun VuelosScreen(
    onNavigateToRegistroVuelo: () -> Unit,
    onNavigateToAsignacion: () -> Unit,
    onNavigateToOperador: () -> Unit,
    onNavigateToCamara: () -> Unit,
    viewModel: GestionVuelosViewModel = viewModel()
) {
    val context = LocalContext.current

    Scaffold(
        topBar = {
            Header(title = "VUELOS", onBack = onNavigateToOperador)
        },
        bottomBar = {
            Footer()
        }
    ) { innerPadding ->

        ScreenContent(innerPadding) {

            ScreenTitle(
                title = "Gestión de Vuelos",
                subtitle = "Registra vuelos, asigna pasajeros y adjunta evidencia."
            )

            PrimaryButton(
                text = "Registrar Nuevo Vuelo",
                icon = Icons.Filled.Add,
                onClick = {
                    onNavigateToRegistroVuelo()
                }
            )

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MenuGridTile(
                    icon = Icons.AutoMirrored.Filled.List,
                    title = "Asignar",
                    subtitle = "Pasajeros a un vuelo",
                    onClick = {
                        onNavigateToAsignacion()
                    },
                    modifier = Modifier.weight(1f)
                )
                MenuGridTile(
                    icon = Icons.Filled.Create,
                    title = "Evidencia",
                    subtitle = "Fotografía de la operación",
                    onClick = {
                        onNavigateToCamara()
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            SectionHeader(
                title = "Vuelos registrados",
                subtitle = if (viewModel.consultaRealizada)
                    "Total: ${viewModel.vuelos.size}" else null,
                action = {
                    RefreshAction(
                        onClick = {
                            viewModel.cargarVuelos(context)
                        },
                        text = if (viewModel.consultaRealizada) "Actualizar" else "Cargar"
                    )
                }
            )

            if (!viewModel.consultaRealizada) {

                EmptyState("Carga los vuelos para ver el listado.")

            } else if (viewModel.vuelos.isEmpty()) {

                EmptyState("No hay vuelos registrados.")

            } else {

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    for (vuelo in viewModel.vuelos) {

                        val minutos =
                            (vuelo.horasVueloConsumidas * 60)
                                .roundToInt()

                        val horasTexto =
                            String.format(
                                "%.2f",
                                vuelo.horasVueloConsumidas
                            )
                                .trimEnd('0')
                                .trimEnd('.', ',')

                        SectionCard(
                            title = vuelo.matricula,
                            subtitle = vuelo.modelo
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                InfoLine("Piloto", vuelo.piloto)
                                InfoLine("Tripulantes", "${vuelo.numeroTripulantes}")
                                InfoLine(
                                    "Horómetro",
                                    "${vuelo.horometroInicial} → ${vuelo.horometroFinal}"
                                )
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            InfoLine(
                                "Tiempo de vuelo",
                                "$horasTexto h · $minutos min",
                                valueColor = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}
