package com.example.capebe.ui.screen

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Create
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.capebe.model.PasajeroApiModel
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
import com.example.capebe.ui.components.TagBadge
import com.example.capebe.ui.theme.ErrorContainer
import com.example.capebe.ui.theme.SuccessContainer
import com.example.capebe.ui.theme.SuccessGreen
import com.example.capebe.ui.viewmodel.GestionPasajerosViewModel

@Composable
fun PasajerosListaScreen(
    onEditar: (Long) -> Unit,
    onVolver: () -> Unit,
    viewModel: GestionPasajerosViewModel = viewModel()
) {
    val context = LocalContext.current

    // Se actualiza sola cada 5 s con los cambios de otros dispositivos.
    AutoRefresh { viewModel.cargarPasajeros() }

    // Pasajero que espera confirmacion para eliminarse.
    var porEliminar by remember { mutableStateOf<PasajeroApiModel?>(null) }

    Scaffold(
        topBar = { Header(title = "PASAJEROS", onBack = onVolver) },
        bottomBar = { Footer() }
    ) { innerPadding ->

        ScreenContent(innerPadding) {

            ScreenTitle(
                title = "Pasajeros registrados",
                subtitle = if (viewModel.consultaRealizada)
                    "Total: ${viewModel.pasajeros.size}" else null
            )

            viewModel.errorMessage?.let {
                MessageBanner(text = it, type = MessageType.Error)
            }

            if (!viewModel.consultaRealizada) {

                EmptyState("Cargando pasajeros...")

            } else if (viewModel.pasajeros.isEmpty()) {

                EmptyState("No hay pasajeros registrados.")

            } else {

                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    for (pasajero in viewModel.pasajeros) {

                        val id = pasajero.id ?: continue
                        val firmado = pasajero.estadoConsentimiento == "Firmado"

                        SectionCard(
                            title = pasajero.nombreCompleto,
                            subtitle = "Cédula: ${pasajero.cedulaIdentidad}"
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                InfoLine("Categoría", pasajero.categoria)
                                InfoLine("Peso", "${pasajero.peso} kg")
                            }

                            TagBadge(
                                text = "Consentimiento: ${pasajero.estadoConsentimiento}",
                                containerColor = if (firmado) SuccessContainer else ErrorContainer,
                                contentColor = if (firmado) SuccessGreen
                                else MaterialTheme.colorScheme.error
                            )

                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                TextButton(onClick = { onEditar(id) }) {
                                    Icon(
                                        Icons.Filled.Create,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text("Editar")
                                }
                                TextButton(
                                    onClick = { porEliminar = pasajero },
                                    enabled = viewModel.eliminandoId == null
                                ) {
                                    Icon(
                                        Icons.Filled.Delete,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        if (viewModel.eliminandoId == id)
                                            "Eliminando..." else "Eliminar",
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Confirmacion antes de eliminar.
    porEliminar?.let { pasajero ->
        AlertDialog(
            onDismissRequest = { porEliminar = null },
            title = { Text("Eliminar pasajero") },
            text = {
                Text(
                    "¿Eliminar a ${pasajero.nombreCompleto}? " +
                            "También se quitará de su vuelo asignado. " +
                            "Esta acción no se puede deshacer."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        porEliminar = null
                        viewModel.eliminar(pasajero) {
                            Toast.makeText(
                                context,
                                "Pasajero eliminado.",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                ) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { porEliminar = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}
