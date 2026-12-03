package com.example.capebe.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.capebe.ui.components.AutoRefresh
import com.example.capebe.ui.components.EmptyState
import com.example.capebe.ui.components.Footer
import com.example.capebe.ui.components.Header
import com.example.capebe.ui.components.InfoLine
import com.example.capebe.ui.components.MessageBanner
import com.example.capebe.ui.components.MessageType
import com.example.capebe.ui.components.ScreenContent
import com.example.capebe.ui.components.ScreenTitle
import com.example.capebe.ui.components.SectionCard
import com.example.capebe.ui.viewmodel.GestionVuelosViewModel
import kotlin.math.roundToInt

@Composable
fun VuelosListaScreen(
    onVolver: () -> Unit,
    viewModel: GestionVuelosViewModel = viewModel()
) {
    // Datos compartidos en Render, refrescados cada 5 s.
    AutoRefresh { viewModel.cargarVuelos() }

    Scaffold(
        topBar = {
            Header(title = "VUELOS", onBack = onVolver)
        },
        bottomBar = {
            Footer()
        }
    ) { innerPadding ->

        ScreenContent(innerPadding) {

            ScreenTitle(
                title = "Vuelos registrados",
                subtitle = if (viewModel.consultaRealizada)
                    "Total: ${viewModel.vuelos.size}" else null
            )

            viewModel.errorMessage?.let {
                MessageBanner(text = it, type = MessageType.Error)
            }

            if (!viewModel.consultaRealizada) {

                EmptyState("Cargando vuelos...")

            } else if (viewModel.vuelos.isEmpty()) {

                EmptyState("No hay vuelos registrados.")

            } else {

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    for (vuelo in viewModel.vuelos) {

                        val horas = vuelo.horasVueloConsumidas
                            ?: (vuelo.horometroFinal - vuelo.horometroInicial)

                        val minutos =
                            (horas * 60)
                                .roundToInt()

                        val horasTexto =
                            String.format(
                                "%.2f",
                                horas
                            )
                                .trimEnd('0')
                                .trimEnd('.', ',')

                        SectionCard(
                            title = vuelo.matricula,
                            subtitle = vuelo.modelo
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                InfoLine("Piloto", vuelo.piloto)
                                InfoLine("Tripulantes", "${vuelo.tripulantes}")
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
