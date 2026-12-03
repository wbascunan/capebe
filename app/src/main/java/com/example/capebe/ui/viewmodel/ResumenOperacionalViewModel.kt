package com.example.capebe.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.capebe.data.repository.AsignacionRepository
import com.example.capebe.data.repository.PasajeroRepository
import com.example.capebe.data.repository.VueloRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class ResumenOperacionalViewModel(
    private val pasajeroRepository: PasajeroRepository = PasajeroRepository(),
    private val vueloRepository: VueloRepository = VueloRepository(),
    private val asignacionRepository: AsignacionRepository = AsignacionRepository()
) : ViewModel() {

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
                val pasajeros = pasajeroRepository.listar()
                val vuelos = vueloRepository.listar()
                val asignaciones = asignacionRepository.listar()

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
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                errorMessage = "Sin conexión. Reintentando..."
            }
        }
    }
}
