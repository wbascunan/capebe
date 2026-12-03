package com.example.capebe.ui.screen

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.capebe.model.RolUsuario
import com.example.capebe.ui.components.Footer
import com.example.capebe.ui.components.Header
import com.example.capebe.ui.components.MessageBanner
import com.example.capebe.ui.components.MessageType
import com.example.capebe.ui.components.PrimaryButton
import com.example.capebe.ui.components.ScreenContent
import com.example.capebe.ui.components.ScreenTitle
import com.example.capebe.ui.components.SectionCard
import com.example.capebe.ui.components.SelectableOption
import com.example.capebe.ui.viewmodel.RegisterViewModel

@Composable
fun RegisterScreen(
    onNavigateToLogin: () -> Unit,
    onNavigateToInicio: () -> Unit = {},
    viewModel: RegisterViewModel = viewModel()
) {
    val state = viewModel.uiState

    val context = LocalContext.current

    Scaffold(
        topBar = {
            Header("REGISTRO DE USUARIO", onBack = onNavigateToInicio)
        },
        bottomBar = {
            Footer()
        }
    ) { innerPadding ->

        ScreenContent(innerPadding) {

            ScreenTitle(
                title = "Crear cuenta",
                subtitle = "Completa tus datos para registrarte en CAPEBE."
            )

            // Seleccionar el rol que se guardara en Room.
            SectionCard(title = "Tipo de cuenta") {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    SelectableOption(
                        title = "Invitado",
                        selected = viewModel.rol == RolUsuario.INVITADO,
                        onClick = {
                            viewModel.onRolChanged(RolUsuario.INVITADO)
                        },
                        modifier = Modifier.weight(1f)
                    )
                    SelectableOption(
                        title = "Colaborador",
                        selected = viewModel.rol == RolUsuario.COLABORADOR,
                        onClick = {
                            viewModel.onRolChanged(RolUsuario.COLABORADOR)
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            SectionCard(title = "Datos personales") {

                OutlinedTextField(
                    value = state.name,
                    onValueChange = {
                        viewModel.onNameChanged(it)
                    },
                    label = {
                        Text("Nombre Completo")
                    },
                    leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = state.email,
                    onValueChange = {
                        viewModel.onEmailChanged(it)
                    },
                    label = {
                        Text("Correo Electrónico")
                    },
                    leadingIcon = { Icon(Icons.Filled.Email, contentDescription = null) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Email
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            SectionCard(title = "Seguridad") {

                OutlinedTextField(
                    value = state.password,
                    onValueChange = {
                        viewModel.onPasswordChanged(it)
                    },
                    label = {
                        Text("Contraseña")
                    },
                    leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password
                    ),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = state.confirmPassword,
                    onValueChange = {
                        viewModel.onConfirmPasswordChanged(it)
                    },
                    label = {
                        Text("Repetir Contraseña")
                    },
                    leadingIcon = { Icon(Icons.Filled.Lock, contentDescription = null) },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Password
                    ),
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
                text = "Registrarse",
                onClick = {

                    viewModel.onRegisterClick(context) {

                        Toast.makeText(
                            context,
                            "¡Registro exitoso! Por favor inicia sesión.",
                            Toast.LENGTH_SHORT
                        ).show()

                        onNavigateToLogin()
                    }
                }
            )

            TextButton(
                onClick = {
                    onNavigateToInicio()
                },
                modifier = Modifier.align(Alignment.CenterHorizontally)
            ) {
                Icon(
                    imageVector = Icons.Filled.Home,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = "Ir a inicio")
            }
        }
    }
}
