package com.example.capebe.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.capebe.data.api.RetrofitAsignacion
import com.example.capebe.data.api.RetrofitPasajero
import com.example.capebe.data.api.RetrofitVuelo
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class ResumenOperacionalViewModel : ViewModel() {

    var totalPasajeros by mutableStateOf(0)
        private set

    var consentimientosFirmados by mutableStateOf(0)
        private set

    var totalVuelos by mutableStateOf(0)
        private set

    var totalAsignaciones by mutableStateOf(0)
        private set

    var resumenCargado by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    private var cargaJob: Job? = null

    // Resumen calculado con los datos compartidos de Render.
    fun cargarResumen() {
        if (cargaJob?.isActive == true) return

        cargaJob = viewModelScope.launch {
            try {
                val pasajeros = RetrofitPasajero.api.listar()
                val vuelos = RetrofitVuelo.api.listar()
                val asignaciones = RetrofitAsignacion.api.listar()

                totalPasajeros = pasajeros.size
                consentimientosFirmados =
                    pasajeros.count { it.estadoConsentimiento == "Firmado" }
                totalVuelos = vuelos.size
                // Solo asignaciones con pasajero y vuelo que aun existen.
                totalAsignaciones = asignaciones.count { a ->
                    pasajeros.any { it.id == a.pasajeroId } &&
                            vuelos.any { it.id == a.vueloId }
                }

                errorMessage = null
                resumenCargado = true
            } catch (e: Exception) {
                errorMessage = "Sin conexión. Reintentando..."
            }
        }
    }
}
