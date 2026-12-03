package com.example.capebe.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel

import com.example.capebe.model.AsignacionApiModel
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
import com.example.capebe.ui.viewmodel.AsignacionApiViewModel

@Composable
fun AsignacionesApiScreen(
    onVolver: () -> Unit,
    vm: AsignacionApiViewModel = viewModel()
) {
    val pasajeros by vm.pasajeros.observeAsState(emptyList())
    val vuelos by vm.vuelos.observeAsState(emptyList())
    val asignaciones by vm.asignaciones.observeAsState(emptyList())
    val error by vm.error.observeAsState()
    val guardando by vm.guardando.observeAsState(false)

    var pasajeroId by remember { mutableStateOf<Long?>(null) }
    var vueloId by remember { mutableStateOf<Long?>(null) }
    var aviso by remember { mutableStateOf("") }

    // Filtrar pasajeros que ya tienen una asignacion.
    val disponibles = pasajeros.filter { p ->
        p.id != null && asignaciones.none { a ->
            a.pasajeroId == p.id
        }
    }

    // Cargar los datos de los microservicios.
    LaunchedEffect(Unit) {
        vm.cargar()
    }

    Scaffold(
        topBar = { Header(title = "ASIGNACIONES", onBack = onVolver) },
        bottomBar = { Footer() }
    ) { padding ->

        ScreenContent(padding) {

            ScreenTitle(
                title = "Asignación de pasajeros",
                subtitle = "Conectado a Spring Boot y PostgreSQL"
            )

            // Seleccionar pasajero (solo los que no tienen asignacion).
            SectionCard(
                title = "1. Selecciona un pasajero",
                subtitle = "Solo se muestran pasajeros sin asignación."
            ) {
                if (disponibles.isEmpty()) {
                    EmptyState(
                        if (pasajeros.isEmpty()) {
                            "No hay pasajeros registrados en PostgreSQL."
                        } else {
                            "Todos los pasajeros ya tienen una asignación. " +
                                    "Registra uno nuevo desde Pasajeros."
                        }
                    )
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    disponibles.forEach { p ->
                        val id = p.id ?: return@forEach

                        SelectableOption(
                            title = p.nombreCompleto,
                            subtitle = "Cédula: ${p.cedulaIdentidad}",
                            selected = pasajeroId == id,
                            onClick = {
                                pasajeroId = id
                            }
                        )
                    }
                }
            }

            // Seleccionar vuelo.
            SectionCard(
                title = "2. Selecciona un vuelo"
            ) {
                if (vuelos.isEmpty()) {
                    EmptyState("No hay vuelos disponibles en el backend.")
                }

                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    vuelos.forEach { v ->
                        if (v.id != null) {
                            SelectableOption(
                                title = "${v.matricula} · ${v.modelo}",
                                subtitle = "Piloto: ${v.piloto}",
                                selected = vueloId == v.id,
                                onClick = { vueloId = v.id }
                            )
                        }
                    }
                }
            }

            if (aviso.isNotEmpty()) {
                MessageBanner(
                    text = aviso,
                    type = if (aviso == "Asignación registrada")
                        MessageType.Success else MessageType.Error
                )
            }

            if (error != null) {
                MessageBanner(text = error ?: "", type = MessageType.Error)
            }

            // Registrar asignacion.
            PrimaryButton(
                text = if (guardando) "Guardando..." else "Registrar asignación",
                icon = Icons.Filled.Check,
                enabled = !guardando,
                onClick = {
                    val pId = pasajeroId
                    val vId = vueloId

                    if (pId == null || vId == null) {
                        aviso = "Selecciona pasajero y vuelo"
                    } else {
                        aviso = ""

                        vm.crear(
                            AsignacionApiModel(
                                pasajeroId = pId,
                                vueloId = vId
                            )
                        ) {
                            pasajeroId = null
                            vueloId = null
                            aviso = "Asignación registrada"
                        }
                    }
                }
            )

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            SectionHeader(
                title = "Asignaciones registradas",
                subtitle = "Total: ${asignaciones.size}",
                action = { RefreshAction(onClick = { vm.cargar() }) }
            )

            if (asignaciones.isEmpty()) {
                EmptyState("Aún no hay asignaciones.")
            }

            // Mostrar nombres en vez de solo ID.
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                asignaciones.forEach { a ->

                    val nombre = pasajeros
                        .find { it.id == a.pasajeroId }
                        ?.nombreCompleto ?: "Pasajero ${a.pasajeroId}"

                    val matricula = vuelos
                        .find { it.id == a.vueloId }
                        ?.matricula ?: "Vuelo ${a.vueloId}"

                    SectionCard(title = nombre) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            InfoLine("Vuelo", matricula)
                            InfoLine("Asignación N°", "${a.id}")
                        }
                    }
                }
            }
        }
    }
}
