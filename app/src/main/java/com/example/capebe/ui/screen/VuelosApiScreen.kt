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

import com.example.capebe.model.VueloApiModel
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
import com.example.capebe.ui.viewmodel.VueloApiViewModel

@Composable
fun VuelosApiScreen(
    onVolver: () -> Unit,
    vm: VueloApiViewModel = viewModel()
) {
    val vuelos by vm.vuelos.observeAsState(emptyList())
    val error by vm.error.observeAsState()
    val guardando by vm.guardando.observeAsState(false)

    var matricula by remember { mutableStateOf("") }
    var modelo by remember { mutableStateOf("") }
    var piloto by remember { mutableStateOf("") }
    var tripulantes by remember { mutableStateOf("") }
    var inicial by remember { mutableStateOf("") }
    var final by remember { mutableStateOf("") }
    var aviso by remember { mutableStateOf("") }

    // Cargar vuelos al abrir la pantalla.
    LaunchedEffect(Unit) {
        vm.cargar()
    }

    Scaffold(
        topBar = { Header(title = "VUELOS", onBack = onVolver) },
        bottomBar = { Footer() }
    ) { padding ->

        ScreenContent(padding) {

            ScreenTitle(
                title = "Gestión de vuelos",
                subtitle = "Registro conectado a Spring Boot"
            )

            SectionCard(title = "Nuevo vuelo") {

                Text(
                    "Datos de la aeronave",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = matricula,
                    onValueChange = { matricula = it },
                    label = { Text("Matrícula (CC-ABC)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = modelo,
                    onValueChange = { modelo = it },
                    label = { Text("Modelo (Cessna 172)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Text(
                    "Datos de la operación",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                OutlinedTextField(
                    value = piloto,
                    onValueChange = { piloto = it },
                    label = { Text("Piloto") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = tripulantes,
                    onValueChange = { tripulantes = it },
                    label = { Text("Cantidad de tripulantes") },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number
                    ),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                Text(
                    "Lecturas del horómetro",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = inicial,
                        onValueChange = { inicial = it },
                        label = { Text("Inicial") },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal
                        ),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )

                    OutlinedTextField(
                        value = final,
                        onValueChange = { final = it },
                        label = { Text("Final") },
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Decimal
                        ),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (aviso.isNotEmpty()) {
                    MessageBanner(
                        text = aviso,
                        type = if (aviso == "Vuelo registrado")
                            MessageType.Success else MessageType.Error
                    )
                }

                PrimaryButton(
                    text = if (guardando) "Guardando..." else "Registrar vuelo",
                    icon = Icons.Filled.Add,
                    enabled = !guardando,
                    onClick = {

                        val trip = tripulantes.toIntOrNull()
                        val ini = inicial.replace(",", ".")
                            .toDoubleOrNull()
                        val fin = final.replace(",", ".")
                            .toDoubleOrNull()

                        if (matricula.isBlank() ||
                            modelo.isBlank() ||
                            piloto.isBlank() ||
                            trip == null || trip <= 0 ||
                            ini == null || fin == null ||
                            !ini.isFinite() || !fin.isFinite() ||
                            ini < 0 || fin <= ini) {

                            aviso = "Revisa los datos del vuelo"

                        } else {

                            aviso = ""

                            vm.crear(
                                VueloApiModel(
                                    matricula = matricula.trim(),
                                    modelo = modelo.trim(),
                                    piloto = piloto.trim(),
                                    tripulantes = trip,
                                    horometroInicial = ini,
                                    horometroFinal = fin
                                )
                            ) {
                                matricula = ""
                                modelo = ""
                                piloto = ""
                                tripulantes = ""
                                inicial = ""
                                final = ""

                                aviso = "Vuelo registrado"
                            }
                        }
                    }
                )
            }

            if (error != null) {
                MessageBanner(text = error ?: "", type = MessageType.Error)
            }

            SectionHeader(
                title = "Vuelos registrados",
                subtitle = "Total en PostgreSQL: ${vuelos.size}",
                action = { RefreshAction(onClick = { vm.cargar() }) }
            )

            if (vuelos.isEmpty()) {
                EmptyState("No hay vuelos registrados.")
            }

            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                vuelos.forEach { vuelo ->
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
                            vuelo.horasVueloConsumidas?.let {
                                InfoLine(
                                    "Horas consumidas",
                                    "$it h",
                                    valueColor = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
