package com.example.capebe.ui.screen

import android.content.Intent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.livedata.observeAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.capebe.ui.components.EmptyState
import com.example.capebe.ui.components.Footer
import com.example.capebe.ui.components.Header
import com.example.capebe.ui.components.InfoLine
import com.example.capebe.ui.components.MessageBanner
import com.example.capebe.ui.components.MessageType
import com.example.capebe.ui.components.RefreshAction
import com.example.capebe.ui.components.ScreenContent
import com.example.capebe.ui.components.SectionCard
import com.example.capebe.ui.components.SectionHeader
import com.example.capebe.ui.viewmodel.VueloApiViewModel

@Composable
fun InvitadoScreen(
    onCerrarSesion: () -> Unit,
    nombreUsuario : String,
    vm: VueloApiViewModel = viewModel()
) {
    val vuelos by vm.vuelos.observeAsState(emptyList())
    val error by vm.error.observeAsState()
    val context = LocalContext.current
    // Consultar vuelos al entrar como invitado.
    LaunchedEffect(Unit) {
        vm.cargar()
    }

    Scaffold(
        topBar = { Header(title = "CAPEBE") },
        bottomBar = { Footer() }
    ) { padding ->

        ScreenContent(padding) {

            // Identificacion del usuario invitado.
            WelcomeCard(
                nombreUsuario = nombreUsuario,
                rol = "INVITADO",
                descripcion = "Bienvenido al Club Aéreo CAPEBE",
                onCerrarSesion = onCerrarSesion
            )

            MessageBanner(
                text = "Modo consulta: puedes ver vuelos, pero no registrar operaciones."
            )

            SectionHeader(
                title = "Vuelos disponibles",
                subtitle = "${vuelos.size} vuelos para consulta",
                action = { RefreshAction(onClick = { vm.cargar() }) }
            )

            if (error != null) {
                MessageBanner(text = error ?: "", type = MessageType.Error)
            }

            if (vuelos.isEmpty() && error == null) {
                EmptyState("No hay vuelos para mostrar.")
            }

            // Consulta de vuelos sin permitir modificaciones.
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                vuelos.forEach { vuelo ->
                    SectionCard(
                        title = vuelo.matricula,
                        subtitle = vuelo.modelo
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            InfoLine("Piloto", vuelo.piloto)
                            InfoLine("Tripulantes", "${vuelo.tripulantes}")
                            vuelo.horasVueloConsumidas?.let { horas ->
                                InfoLine(
                                    "Horas de vuelo",
                                    "$horas h",
                                    valueColor = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        // Recurso nativo: compartir informacion del vuelo.
                        TextButton(
                            onClick = {
                                val mensaje = """
                                    Club Aéreo CAPEBE
                                    Matrícula: ${vuelo.matricula}
                                    Modelo: ${vuelo.modelo}
                                """.trimIndent()

                                val intent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_TEXT, mensaje)
                                }

                                context.startActivity(
                                    Intent.createChooser(
                                        intent,
                                        "Compartir información del vuelo"
                                    )
                                )
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Share,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Compartir vuelo")
                        }
                    }
                }
            }
        }
    }
}
