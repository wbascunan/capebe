package com.example.capebe.ui.screen

import android.widget.Toast
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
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
import com.example.capebe.ui.components.SectionHeader
import com.example.capebe.ui.viewmodel.FirmaViewModel

@Composable
fun ConsentimientoScreen(
    onNavigateToPasajeros: () -> Unit,
    onVolver: () -> Unit = onNavigateToPasajeros,
    viewModel: FirmaViewModel = viewModel()
) {
    val context = LocalContext.current

    Scaffold(
        topBar = {
            Header(title = "CONSENTIMIENTO Y FIRMA", onBack = onVolver)
        },
        bottomBar = {
            Footer()
        }
    ) { innerPadding ->

        // Sin scroll para no interferir con el trazo de la firma.
        ScreenContent(innerPadding, scrollable = false) {

            ScreenTitle(
                title = "Consentimiento de Vuelo"
            )

            MessageBanner(
                text = "El pasajero declara aceptar las condiciones del vuelo recreativo. " +
                        "Al guardar la firma, el pasajero queda registrado."
            )

            SectionCard {

                SectionHeader(
                    title = "Firma del pasajero",
                    subtitle = "Firma con el dedo dentro del recuadro.",
                    action = {
                        TextButton(
                            onClick = {
                                viewModel.limpiarFirma()
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Delete,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(text = "Limpiar")
                        }
                    }
                )

                Canvas(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(MaterialTheme.shapes.small)
                        .border(
                            BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                            MaterialTheme.shapes.small
                        )
                        .pointerInput(Unit) {

                            detectDragGestures(

                                onDragStart = { offset ->
                                    viewModel.agregarPunto(offset)
                                },

                                onDragEnd = {
                                    viewModel.terminarTrazo()
                                },

                                onDragCancel = {
                                    viewModel.terminarTrazo()
                                },

                                onDrag = { change, _ ->
                                    viewModel.agregarPunto(
                                        change.position
                                    )
                                }
                            )
                        }
                ) {

                    drawRect(color = Color.White)

                    var puntoAnterior: Offset? = null

                    for (punto in viewModel.puntos) {

                        if (punto == null) {

                            puntoAnterior = null

                        } else {

                            if (puntoAnterior != null) {

                                drawLine(
                                    color = Color(0xFF0F2236),
                                    start = puntoAnterior!!,
                                    end = punto,
                                    strokeWidth = 5f
                                )
                            }

                            puntoAnterior = punto
                        }
                    }
                }
            }

            if (viewModel.errorMessage != null) {
                MessageBanner(
                    text = viewModel.errorMessage!!,
                    type = MessageType.Error
                )
            }

            PrimaryButton(
                text = if (viewModel.guardando) "Guardando..." else "Guardar Firma",
                icon = Icons.Filled.Check,
                enabled = !viewModel.guardando,
                onClick = {

                    viewModel.guardarFirma(context) {

                        Toast.makeText(
                            context,
                            "Pasajero registrado y consentimiento firmado.",
                            Toast.LENGTH_SHORT
                        ).show()

                        onNavigateToPasajeros()
                    }
                }
            )
        }
    }
}
