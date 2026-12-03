package com.example.capebe.ui.viewmodel

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.capebe.data.repository.VueloRepository
import com.example.capebe.model.VueloApiModel
import com.example.capebe.model.VueloModel
import kotlinx.coroutines.launch
import kotlin.math.round

class VueloViewModel(
    private val repository: VueloRepository = VueloRepository()
) : ViewModel() {

    var uiState by mutableStateOf(VueloModel())
        private set

    var guardando by mutableStateOf(false)
        private set

    fun onMatriculaChanged(matricula: String) {
        uiState = uiState.copy(
            matricula = matricula,
            errorMessage = null
        )
    }

    fun onModeloChanged(modelo: String) {
        uiState = uiState.copy(
            modelo = modelo,
            errorMessage = null
        )
    }

    fun onPilotoChanged(piloto: String) {
        uiState = uiState.copy(
            piloto = piloto,
            errorMessage = null
        )
    }

    fun onTripulantesChanged(numeroTripulantes: String) {
        uiState = uiState.copy(
            numeroTripulantes = numeroTripulantes,
            errorMessage = null
        )
    }

    fun onHorometroInicialChanged(horometroInicial: String) {
        uiState = uiState.copy(
            horometroInicial = horometroInicial,
            errorMessage = null
        )
    }

    fun onHorometroFinalChanged(horometroFinal: String) {
        uiState = uiState.copy(
            horometroFinal = horometroFinal,
            errorMessage = null
        )
    }

    fun onRegistrarClick(
        context: Context,
        onSuccess: () -> Unit
    ) {
        val state = uiState

        if (
            state.matricula.isBlank() ||
            state.modelo.isBlank() ||
            state.piloto.isBlank() ||
            state.numeroTripulantes.isBlank() ||
            state.horometroInicial.isBlank() ||
            state.horometroFinal.isBlank()
        ) {
            uiState = uiState.copy(
                errorMessage = "Completa todos los campos."
            )
            return
        }

        val tripulantes =
            state.numeroTripulantes.toIntOrNull()

        val horometroInicial =
            state.horometroInicial
                .replace(",", ".")
                .toDoubleOrNull()

        val horometroFinal =
            state.horometroFinal
                .replace(",", ".")
                .toDoubleOrNull()

        if (
            tripulantes == null ||
            horometroInicial == null ||
            horometroFinal == null
        ) {
            uiState = uiState.copy(
                errorMessage = "Revisa los valores numéricos ingresados."
            )
            return
        }

        if (tripulantes <= 0) {
            uiState = uiState.copy(
                errorMessage = "El número de tripulantes debe ser mayor a 0."
            )
            return
        }

        if (horometroInicial < 0 || horometroFinal < 0) {
            uiState = uiState.copy(
                errorMessage = "Las lecturas del horómetro no pueden ser negativas."
            )
            return
        }

        if (horometroFinal <= horometroInicial) {
            uiState = uiState.copy(
                errorMessage = "La lectura final debe ser mayor a la inicial."
            )
            return
        }

        val diferencia = horometroFinal - horometroInicial

        val horasConsumidas =
            round(diferencia * 100) / 100

        if (guardando) return

        viewModelScope.launch {
            guardando = true

            try {
                // POST a Render: el vuelo queda visible en todos los
                // dispositivos.
                repository.crear(
                    VueloApiModel(
                        matricula = state.matricula.trim(),
                        modelo = state.modelo.trim(),
                        piloto = state.piloto.trim(),
                        tripulantes = tripulantes,
                        horometroInicial = horometroInicial,
                        horometroFinal = horometroFinal,
                        horasVueloConsumidas = horasConsumidas
                    )
                )

                uiState = uiState.copy(
                    errorMessage = null
                )

                onSuccess()

            } catch (e: Exception) {
                uiState = uiState.copy(
                    errorMessage = "No se pudo guardar. " +
                            "Revisa la conexión e intenta de nuevo."
                )
            } finally {
                guardando = false
            }
        }
    }
}