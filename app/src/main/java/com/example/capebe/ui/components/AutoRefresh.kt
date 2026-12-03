package com.example.capebe.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.repeatOnLifecycle
import kotlinx.coroutines.delay

/**
 * Vuelve a consultar el backend cada [intervaloMs] mientras la pantalla
 * esté visible. Así los datos que otro celular agrega aparecen solos.
 * Se pausa cuando la app pasa a segundo plano y se reanuda al volver.
 */
@Composable
fun AutoRefresh(
    intervaloMs: Long = 5_000,
    onRefresh: () -> Unit
) {
    val lifecycleOwner = LocalLifecycleOwner.current
    val refrescar by rememberUpdatedState(onRefresh)

    LaunchedEffect(lifecycleOwner, intervaloMs) {
        lifecycleOwner.repeatOnLifecycle(Lifecycle.State.STARTED) {
            while (true) {
                refrescar()
                delay(intervaloMs)
            }
        }
    }
}
