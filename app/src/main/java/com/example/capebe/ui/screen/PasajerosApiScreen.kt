package com.example.capebe.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

import com.example.capebe.model.PasajeroApiModel
import com.example.capebe.ui.components.EmptyState
import com.example.capebe.ui.components.Header
import com.example.capebe.ui.components.Footer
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
import com.example.capebe.ui.viewmodel.PasajeroApiViewModel

@Composable
fun PasajerosApiScreen(
    onVolver: () -> Unit,
    vm: PasajeroApiViewModel = viewModel()
) {
    val pasajeros by vm.lista.observeAsState(emptyList())
    val error by vm.error.observeAsState()
    val guardando by vm.guardando.observeAsState(false)

    var cedula by remember { mutableStateOf("") }
    var nombre by remember { mutableStateOf("") }
    var peso by remember { mutableStateOf("") }
    var categoria by remember { mutableStateOf("Socio Club") }
    var aviso by remember { mutableStateOf("") }

    // Cargar pasajeros desde el backend.
    LaunchedEffect(Unit) {
        vm.cargar()
    }

    Scaffold(
        topBar = {
            // Regresar al panel del operador.
            Header(title = "PASAJEROS", onBack = onVolver)
        },
        bottomBar = {
            Footer()
        }
    ) { innerPadding ->

        ScreenContent(innerPadding) {

            ScreenTitle(
                title = "Gestión de pasajeros",
                subtitle = "Registro conectado a Spring Boot y PostgreSQL"
            )

            // Formulario de pasajeros.
            SectionCard(title = "Nuevo pasajero") {

                OutlinedTextField(
                    value = cedula,
                    onValueChange = { cedula = it },
                    label = { Text("Cédula de identidad") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = { Text("Nombre completo") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    text = "Categoría de socio",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                SelectableOption(
                    title = "Socio Club",
                    selected = categoria == "Socio Club",
                    onClick = {
                        categoria = "Socio Club"
                    }
                )

                SelectableOption(
                    title = "Socio Bienestar BancoEstado",
                    selected = categoria == "Socio Bienestar BancoEstado",
                    onClick = {
                        categoria = "Socio Bienestar BancoEstado"
                    }
                )

                OutlinedTextField(
                    value = peso,
                    onValueChange = { peso = it },
                    label = { Text("Peso verificado") },
                    suffix = { Text("kg") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Decimal
                    ),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                // Mensajes del formulario.
                if (aviso.isNotEmpty()) {
                    MessageBanner(
                        text = aviso,
                        type = if (aviso == "Pasajero registrado")
                            MessageType.Success else MessageType.Error
                    )
                }

                // Validar y registrar mediante Retrofit.
                PrimaryButton(
                    text = if (guardando) "Guardando..." else "Registrar pasajero",
                    icon = Icons.Filled.Add,
                    enabled = !guardando,
                    onClick = {
                        val kg = peso.replace(",", ".")
                            .toDoubleOrNull()

                        if (cedula.isBlank() ||
                            nombre.isBlank() ||
                            kg == null ||
                            !kg.isFinite() ||
                            kg <= 0) {

                            aviso = "Revisa los datos ingresados"

                        } else {
                            aviso = ""

                            vm.crear(
                                PasajeroApiModel(
                                    cedulaIdentidad = cedula.trim(),
                                    nombreCompleto = nombre.trim(),
                                    categoria = categoria,
                                    peso = kg
                                )
                            ) {
                                cedula = ""
                                nombre = ""
                                peso = ""
                                aviso = "Pasajero registrado"
                            }
                        }
                    }
                )
            }

            // Error de conexión o del backend.
            if (error != null) {
                MessageBanner(text = error ?: "", type = MessageType.Error)
            }

            SectionHeader(
                title = "Pasajeros registrados",
                subtitle = "Total en PostgreSQL: ${pasajeros.size}",
                action = { RefreshAction(onClick = { vm.cargar() }) }
            )

            if (pasajeros.isEmpty()) {
                EmptyState("No hay pasajeros registrados.")
            }

            // Lista recibida desde Spring Boot.
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                pasajeros.forEach { p ->
                    SectionCard(
                        title = p.nombreCompleto,
                        subtitle = "Cédula: ${p.cedulaIdentidad}"
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            InfoLine("Categoría", p.categoria)
                            InfoLine("Peso", "${p.peso} kg")
                            InfoLine("Consentimiento", "${p.estadoConsentimiento}")
                        }
                    }
                }
            }
        }
    }
}
