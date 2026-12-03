package com.example.capebe.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.capebe.data.repository.ClimaRepository
import com.example.capebe.model.Clima
import com.example.capebe.model.Ubicacion
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class ClimaViewModel(
    private val repository: ClimaRepository = ClimaRepository()
) : ViewModel() {

    val ubicaciones: List<Ubicacion> = ClimaRepository.UBICACIONES

    var ubicacion by mutableStateOf(ubicaciones.first())
        private set

    var clima by mutableStateOf<Clima?>(null)
        private set

    var cargando by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    private var cargaJob: Job? = null

    // Numero de la consulta vigente (solo esa apaga el indicador).
    private var consultaActual = 0

    fun seleccionarUbicacion(nueva: Ubicacion) {
        if (nueva == ubicacion) return
        ubicacion = nueva
        clima = null
        cargar(forzar = true)
    }

    fun cargar(forzar: Boolean = false) {
        if (cargaJob?.isActive == true) {
            if (!forzar) return
            cargaJob?.cancel()
        }

        val lugar = ubicacion
        val consulta = ++consultaActual
        cargaJob = viewModelScope.launch {
            cargando = true
            try {
                clima = repository.obtenerClima(lugar)
                errorMessage = null
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                errorMessage = "No se pudo obtener el clima. Revisa la conexión."
            } finally {
                if (consulta == consultaActual) cargando = false
            }
        }
    }
}
