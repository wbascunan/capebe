package com.example.capebe.ui.viewmodel

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.capebe.data.repository.PasajeroRepository
import com.example.capebe.model.FirmaCodec
import com.example.capebe.model.PasajeroPendiente
import kotlinx.coroutines.launch

class FirmaViewModel(
    private val repository: PasajeroRepository = PasajeroRepository()
) : ViewModel() {

    var puntos by mutableStateOf<List<Offset?>>(emptyList())
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    var guardando by mutableStateOf(false)
        private set

    fun agregarPunto(punto: Offset) {
        puntos = puntos + punto
        errorMessage = null
    }

    fun terminarTrazo() {
        puntos = puntos + null
    }

    fun limpiarFirma() {
        puntos = emptyList()
        errorMessage = null
    }

    fun guardarFirma(
        context: Context,
        onSuccess: () -> Unit
    ) {

        if (puntos.filterNotNull().isEmpty()) {
            errorMessage = "Debe ingresar una firma."
            return
        }

        val pendiente = PasajeroPendiente.datos

        if (pendiente == null) {
            errorMessage = "Primero registra los datos del pasajero."
            return
        }

        if (guardando) return

        viewModelScope.launch {
            guardando = true
            errorMessage = null

            try {
                // POST a Render: el pasajero queda registrado y firmado,
                // visible para todos los dispositivos.
                repository.crear(
                    pendiente.copy(
                        estadoConsentimiento = "Firmado",
                        firma = FirmaCodec.codificar(puntos)
                    )
                )

                PasajeroPendiente.datos = null
                onSuccess()

            } catch (e: Exception) {
                errorMessage = "No se pudo guardar. " +
                        "Revisa la conexión e intenta de nuevo."
            } finally {
                guardando = false
            }
        }
    }
}
