package com.example.capebe.ui.screen

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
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
import com.example.capebe.ui.components.SectionHeader
import com.example.capebe.ui.viewmodel.CamaraViewModel

@Composable
fun CamaraScreen(
    onNavigateToVuelos: () -> Unit,
    viewModel: CamaraViewModel = viewModel()
) {
    val context = LocalContext.current

    val cameraLauncher =
        rememberLauncherForActivityResult(
            contract =
                ActivityResultContracts.TakePicturePreview()
        ) { bitmap ->

            viewModel.actualizarFoto(bitmap)
        }

    val imageLauncher =
        rememberLauncherForActivityResult(
            contract =
                ActivityResultContracts.GetContent()
        ) { uri ->

            if (uri != null) {

                val inputStream =
                    context.contentResolver
                        .openInputStream(uri)

                val bitmap =
                    BitmapFactory.decodeStream(
                        inputStream
                    )

                viewModel.actualizarFoto(bitmap)

                inputStream?.close()
            }
        }

    Scaffold(
        topBar = {
            Header(title = "EVIDENCIA OPERACIONAL", onBack = onNavigateToVuelos)
        },
        bottomBar = {
            Footer()
        }
    ) { innerPadding ->

        ScreenContent(innerPadding) {

            ScreenTitle(
                title = "Registro de evidencia",
                subtitle = "Adjunta una fotografía como respaldo de la operación."
            )

            SectionCard(
                title = "Agregar evidencia",
                subtitle = "Toma una fotografía o elige una imagen del dispositivo."
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    PrimaryButton(
                        text = "Cámara",
                        icon = Icons.Filled.Add,
                        onClick = {
                            cameraLauncher.launch(null)
                        },
                        modifier = Modifier.weight(1f)
                    )
                    SecondaryButton(
                        text = "Galería",
                        icon = Icons.Filled.Search,
                        onClick = {
                            imageLauncher.launch("image/*")
                        },
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (viewModel.foto != null) {

                SectionCard {

                    SectionHeader(
                        title = "Evidencia seleccionada",
                        action = {
                            TextButton(
                                onClick = {
                                    viewModel.eliminarFoto()
                                }
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Delete,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(text = "Quitar")
                            }
                        }
                    )

                    Image(
                        bitmap =
                            viewModel.foto!!
                                .asImageBitmap(),
                        contentDescription =
                            "Evidencia operacional",
                        contentScale =
                            ContentScale.Fit,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(MaterialTheme.shapes.small)
                    )

                    MessageBanner(
                        text = "Evidencia cargada correctamente",
                        type = MessageType.Success
                    )
                }
            } else {
                EmptyState("Aún no hay evidencia adjunta.")
            }
        }
    }
}
