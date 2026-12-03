package com.example.capebe.ui.viewmodel

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.capebe.model.PasajeroApiModel
import com.example.capebe.model.PasajeroModel
import com.example.capebe.model.PasajeroPendiente

class PasajeroViewModel : ViewModel() {

    var uiState by mutableStateOf(PasajeroModel())
        private set

    fun onCedulaChanged(cedula: String) {
        uiState = uiState.copy(
            cedulaIdentidad = cedula,
            errorMessage = null
        )
    }

    fun onNombreChanged(nombre: String) {
        uiState = uiState.copy(
            nombreCompleto = nombre,
            errorMessage = null
        )
    }

    fun onCategoriaChanged(categoria: String) {
        uiState = uiState.copy(
            categoria = categoria,
            errorMessage = null
        )
    }

    fun onPesoChanged(peso: String) {
        uiState = uiState.copy(
            peso = peso,
            errorMessage = null
        )
    }

    fun onRegistrarClick(
        context: Context,
        onSuccess: () -> Unit
    ) {
        val state = uiState

        if (
            state.cedulaIdentidad.isBlank() ||
            state.nombreCompleto.isBlank() ||
            state.categoria.isBlank() ||
            state.peso.isBlank()
        ) {
            uiState = uiState.copy(
                errorMessage = "Por favor completa todos los campos."
            )
            return
        }

        val pesoPasajero =
            state.peso
                .replace(",", ".")
                .toDoubleOrNull()

        if (pesoPasajero == null) {
            uiState = uiState.copy(
                errorMessage = "Ingresa un peso válido."
            )
            return
        }

        if (pesoPasajero <= 0) {
            uiState = uiState.copy(
                errorMessage = "El peso debe ser mayor a 0 kg."
            )
            return
        }

        // Los datos quedan pendientes y se envian a Render al firmar
        // el consentimiento (el backend no permite editar un pasajero).
        PasajeroPendiente.datos = PasajeroApiModel(
            cedulaIdentidad = state.cedulaIdentidad.trim(),
            nombreCompleto = state.nombreCompleto.trim(),
            categoria = state.categoria,
            peso = pesoPasajero,
            estadoConsentimiento = "Pendiente"
        )

        uiState = uiState.copy(
            errorMessage = null
        )

        onSuccess()
    }
}