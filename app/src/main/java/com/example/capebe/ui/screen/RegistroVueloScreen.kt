package com.example.capebe.ui.screen

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.capebe.ui.components.Footer
import com.example.capebe.ui.components.Header
import com.example.capebe.ui.components.MessageBanner
import com.example.capebe.ui.components.MessageType
import com.example.capebe.ui.components.PrimaryButton
import com.example.capebe.ui.components.ScreenContent
import com.example.capebe.ui.components.ScreenTitle
import com.example.capebe.ui.components.SectionCard
import com.example.capebe.ui.viewmodel.VueloViewModel
import kotlin.math.round
import kotlin.math.roundToInt

@Composable
fun RegistroVueloScreen(
    onNavigateToVuelos: () -> Unit,
    onVolver: () -> Unit = onNavigateToVuelos,
    viewModel: VueloViewModel = viewModel()
) {
    val state = viewModel.uiState
    val context = LocalContext.current

    val horometroInicial =
        state.horometroInicial
            .replace(",", ".")
            .toDoubleOrNull()

    val horometroFinal =
        state.horometroFinal
            .replace(",", ".")
            .toDoubleOrNull()

    Scaffold(
        topBar = {
            Header(title = "REGISTRAR VUELO", onBack = onVolver)
        },
        bottomBar = {
            Footer()
        }
    ) { innerPadding ->

        ScreenContent(innerPadding) {

            ScreenTitle(
                title = "Nuevo vuelo",
                subtitle = "Ingresa los datos de la aeronave y de la operación."
            )

            // DATOS DE LA AERONAVE
            SectionCard(title = "Datos de la aeronave") {

                OutlinedTextField(
                    value = state.matricula,
                    onValueChange = {
                        viewModel.onMatriculaChanged(it)
                    },
                    label = {
                        Text("Matrícula")
                    },
                    supportingText = {
                        Text("Ejemplo: CC-ABC")
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = state.modelo,
                    onValueChange = {
                        viewModel.onModeloChanged(it)
                    },
                    label = {
                        Text("Modelo")
                    },
                    supportingText = {
                        Text("Ejemplo: Cessna 172")
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // OPERACIÓN
            SectionCard(title = "Datos de la operación") {

                OutlinedTextField(
                    value = state.piloto,
                    onValueChange = {
                        viewModel.onPilotoChanged(it)
                    },
                    label = {
                        Text("Piloto al mando")
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = state.numeroTripulantes,
                    onValueChange = {
                        viewModel.onTripulantesChanged(it)
                    },
                    label = {
                        Text("Número de tripulantes")
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // HORÓMETRO
            SectionCard(
                title = "Lecturas del horómetro",
                subtitle = "El horómetro registra las horas acumuladas de uso de la aeronave."
            ) {

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = state.horometroInicial,
                        onValueChange = {
                            viewModel.onHorometroInicialChanged(it)
                        },
                        label = {
                            Text("Inicial")
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal
                        ),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = state.horometroFinal,
                        onValueChange = {
                            viewModel.onHorometroFinalChanged(it)
                        },
                        label = {
                            Text("Final")
                        },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal
                        ),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (
                    horometroInicial != null &&
                    horometroFinal != null &&
                    horometroFinal > horometroInicial
                ) {

                    val horas =
                        round(
                            (horometroFinal - horometroInicial) * 100
                        ) / 100

                    val minutos =
                        (horas * 60).roundToInt()

                    MessageBanner(
                        text = "Tiempo calculado: $horas h · $minutos min",
                        type = MessageType.Info
                    )
                }
            }

            if (state.errorMessage != null) {
                MessageBanner(
                    text = state.errorMessage,
                    type = MessageType.Error
                )
            }

            PrimaryButton(
                text = if (viewModel.guardando) "Guardando..." else "Registrar Vuelo",
                enabled = !viewModel.guardando,
                onClick = {

                    viewModel.onRegistrarClick(context) {

                        Toast.makeText(
                            context,
                            "Vuelo registrado correctamente.",
                            Toast.LENGTH_SHORT
                        ).show()

                        onNavigateToVuelos()
                    }
                }
            )
        }
    }
}
