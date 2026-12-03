package com.example.capebe.ui.screen

import android.widget.Toast
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.capebe.ui.components.Footer
import com.example.capebe.ui.components.Header
import com.example.capebe.ui.components.MessageBanner
import com.example.capebe.ui.components.MessageType
import com.example.capebe.ui.components.PrimaryButton
import com.example.capebe.ui.components.ScreenContent
import com.example.capebe.ui.components.ScreenTitle
import com.example.capebe.ui.components.SectionCard
import com.example.capebe.ui.components.SelectableOption
import com.example.capebe.ui.viewmodel.PasajeroViewModel

@Composable
fun RegistroPasajeroScreen(
    onNavigateToConsentimiento: () -> Unit,
    onNavigateToPasajeros: () -> Unit,
    viewModel: PasajeroViewModel = viewModel()
) {
    val state = viewModel.uiState
    val context = LocalContext.current

    Scaffold(
        topBar = {
            Header(title = "REGISTRAR PASAJERO", onBack = onNavigateToPasajeros)
        },
        bottomBar = {
            Footer()
        }
    ) { innerPadding ->

        ScreenContent(innerPadding) {

            ScreenTitle(
                title = "Nuevo pasajero",
                subtitle = "Ingresa los datos de la persona que participará en la operación."
            )

            // IDENTIFICACIÓN
            SectionCard(title = "Identificación") {

                OutlinedTextField(
                    value = state.cedulaIdentidad,
                    onValueChange = {
                        viewModel.onCedulaChanged(it)
                    },
                    label = {
                        Text("Cédula de identidad")
                    },
                    supportingText = {
                        Text("Documento utilizado para identificar al pasajero.")
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = state.nombreCompleto,
                    onValueChange = {
                        viewModel.onNombreChanged(it)
                    },
                    label = {
                        Text("Nombre completo")
                    },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // CATEGORÍA
            SectionCard(
                title = "Categoría",
                subtitle = "Selecciona la categoría correspondiente."
            ) {
                SelectableOption(
                    title = "Socio Club",
                    selected = state.categoria == "Socio Club",
                    onClick = {
                        viewModel.onCategoriaChanged("Socio Club")
                    }
                )
                SelectableOption(
                    title = "Socio Bienestar BancoEstado",
                    selected = state.categoria == "Socio Bienestar BancoEstado",
                    onClick = {
                        viewModel.onCategoriaChanged(
                            "Socio Bienestar BancoEstado"
                        )
                    }
                )
            }

            // DATOS OPERACIONALES
            SectionCard(title = "Datos operacionales") {

                OutlinedTextField(
                    value = state.peso,
                    onValueChange = {
                        viewModel.onPesoChanged(it)
                    },
                    label = {
                        Text("Peso verificado")
                    },
                    suffix = {
                        Text("kg")
                    },
                    supportingText = {
                        Text("Ingresa el peso verificado del pasajero.")
                    },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal
                    ),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (state.errorMessage != null) {
                MessageBanner(
                    text = state.errorMessage,
                    type = MessageType.Error
                )
            }

            PrimaryButton(
                text = "Continuar a Consentimiento",
                onClick = {

                    viewModel.onRegistrarClick(context) {

                        Toast.makeText(
                            context,
                            "Datos listos. Falta la firma del pasajero.",
                            Toast.LENGTH_SHORT
                        ).show()

                        onNavigateToConsentimiento()
                    }
                }
            )
        }
    }
}
