package com.example.capebe.ui.screen

import android.widget.Toast
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.capebe.ui.components.EmptyState
import com.example.capebe.ui.components.Footer
import com.example.capebe.ui.components.Header
import com.example.capebe.ui.components.MessageBanner
import com.example.capebe.ui.components.MessageType
import com.example.capebe.ui.components.PrimaryButton
import com.example.capebe.ui.components.ScreenContent
import com.example.capebe.ui.components.ScreenTitle
import com.example.capebe.ui.components.SecondaryButton
import com.example.capebe.ui.components.SectionCard
import com.example.capebe.ui.components.SelectableOption
import com.example.capebe.ui.viewmodel.EditarPasajeroViewModel

@Composable
fun EditarPasajeroScreen(
    pasajeroId: Long,
    onVolver: () -> Unit,
    viewModel: EditarPasajeroViewModel = viewModel()
) {
    val context = LocalContext.current

    LaunchedEffect(pasajeroId) {
        viewModel.cargar(pasajeroId)
    }

    Scaffold(
        topBar = { Header(title = "EDITAR PASAJERO", onBack = onVolver) },
        bottomBar = { Footer() }
    ) { innerPadding ->

        ScreenContent(innerPadding) {

            ScreenTitle(
                title = "Editar pasajero",
                subtitle = "La firma de consentimiento se mantiene."
            )

            if (viewModel.noExiste) {
                MessageBanner(
                    text = "Este pasajero ya fue eliminado.",
                    type = MessageType.Error
                )
                SecondaryButton(text = "Volver", onClick = onVolver)
                return@ScreenContent
            }

            viewModel.errorMessage?.let {
                MessageBanner(text = it, type = MessageType.Error)
            }

            if (!viewModel.cargado) {
                EmptyState("Cargando datos del pasajero...")
                return@ScreenContent
            }

            SectionCard(title = "Identificación") {
                OutlinedTextField(
                    value = viewModel.cedula,
                    onValueChange = { viewModel.cedula = it },
                    label = { Text("Cédula de identidad") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = viewModel.nombre,
                    onValueChange = { viewModel.nombre = it },
                    label = { Text("Nombre completo") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            SectionCard(title = "Categoría") {
                listOf("Socio Club", "Socio Bienestar BancoEstado").forEach { opcion ->
                    SelectableOption(
                        title = opcion,
                        selected = viewModel.categoria == opcion,
                        onClick = { viewModel.categoria = opcion }
                    )
                }
            }

            SectionCard(title = "Datos operacionales") {
                OutlinedTextField(
                    value = viewModel.peso,
                    onValueChange = { viewModel.peso = it },
                    label = { Text("Peso verificado") },
                    suffix = { Text("kg") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal
                    ),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            PrimaryButton(
                text = if (viewModel.guardando) "Guardando..." else "Guardar cambios",
                icon = Icons.Filled.Check,
                enabled = !viewModel.guardando,
                onClick = {
                    viewModel.guardar {
                        Toast.makeText(
                            context,
                            "Cambios guardados.",
                            Toast.LENGTH_SHORT
                        ).show()
                        onVolver()
                    }
                }
            )
        }
    }
}
