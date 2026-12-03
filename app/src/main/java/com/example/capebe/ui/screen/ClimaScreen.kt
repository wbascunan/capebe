package com.example.capebe.ui.screen

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.capebe.model.CondicionVuelo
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
import com.example.capebe.ui.viewmodel.ClimaViewModel
import kotlin.math.roundToInt

// Clima actual en el lugar de operación (API externa Open-Meteo).
@Composable
fun ClimaScreen(
    onVolver: () -> Unit,
    viewModel: ClimaViewModel = viewModel()
) {
    // El clima cambia lento: se actualiza cada 5 minutos.
    AutoRefresh(intervaloMs = 300_000) { viewModel.cargar() }

    Scaffold(
        topBar = { Header(title = "CLIMA", onBack = onVolver) },
        bottomBar = { Footer() }
    ) { innerPadding ->

        ScreenContent(innerPadding) {

            ScreenTitle(
                title = "Clima en terreno",
                subtitle = "Condiciones actuales para la operación"
            )

            Row(
                modifier = Modifier.horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                for (lugar in viewModel.ubicaciones) {
                    FilterChip(
                        selected = lugar == viewModel.ubicacion,
                        onClick = { viewModel.seleccionarUbicacion(lugar) },
                        label = { Text(lugar.nombre) }
                    )
                }
            }

            viewModel.errorMessage?.let {
                MessageBanner(text = it, type = MessageType.Error)
            }

            val clima = viewModel.clima

            if (clima == null) {
                if (viewModel.errorMessage == null) EmptyState("Consultando el clima...")
            } else {

                MessageBanner(
                    text = clima.condicion.texto,
                    type = when (clima.condicion) {
                        CondicionVuelo.FAVORABLE -> MessageType.Success
                        CondicionVuelo.PRECAUCION -> MessageType.Info
                        CondicionVuelo.NO_RECOMENDADO -> MessageType.Error
                    }
                )

                SectionCard(
                    title = clima.ubicacion,
                    subtitle = "${clima.descripcion} · ${clima.hora} h"
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        InfoLine(
                            "Temperatura",
                            "${clima.temperatura.roundToInt()} °C",
                            valueColor = MaterialTheme.colorScheme.primary
                        )
                        InfoLine("Viento", "${clima.viento.roundToInt()} km/h ${clima.direccionViento}")
                        InfoLine("Ráfagas", "${clima.rafagas.roundToInt()} km/h")
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    Text(
                        text = "Referencial. La decisión final de volar es del piloto al mando.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Text(
                    text = "Datos: Open-Meteo",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
