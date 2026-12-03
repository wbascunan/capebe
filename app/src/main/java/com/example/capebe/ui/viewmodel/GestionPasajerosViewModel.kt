package com.example.capebe.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.capebe.data.repository.AsignacionRepository
import com.example.capebe.data.repository.PasajeroRepository
import com.example.capebe.model.PasajeroApiModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class GestionPasajerosViewModel(
    private val pasajeroRepository: PasajeroRepository = PasajeroRepository(),
    private val asignacionRepository: AsignacionRepository = AsignacionRepository()
) : ViewModel() {

    var pasajeros by mutableStateOf<List<PasajeroApiModel>>(emptyList())
        private set

    var consultaRealizada by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    // Id del pasajero que se esta eliminando (para deshabilitar el boton).
    var eliminandoId by mutableStateOf<Long?>(null)
        private set

    private var cargaJob: Job? = null

    // GET a Render: pasajeros compartidos por todos los dispositivos.
    // Se llama al abrir la pantalla y cada pocos segundos (AutoRefresh).
    fun cargarPasajeros(forzar: Boolean = false) {
        if (cargaJob?.isActive == true) {
            if (!forzar) return
            cargaJob?.cancel()
        }

        cargaJob = viewModelScope.launch {
            try {
                pasajeros = pasajeroRepository.listar()
                errorMessage = null
                consultaRealizada = true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                errorMessage = "Sin conexión. Reintentando..."
            }
        }
    }

    // Elimina el pasajero y sus asignaciones en todos los dispositivos.
    fun eliminar(pasajero: PasajeroApiModel, onExito: () -> Unit) {
        val id = pasajero.id ?: return
        if (eliminandoId != null) return

        viewModelScope.launch {
            eliminandoId = id

            try {
                // Primero sus asignaciones, para no dejar vuelos con
                // pasajeros que ya no existen.
                asignacionRepository.eliminarPorPasajero(id)

                // También es exito si otro dispositivo ya lo habia eliminado.
                if (pasajeroRepository.eliminar(id)) {
                    pasajeros = pasajeros.filter { it.id != id }
                    errorMessage = null
                    onExito()
                    cargarPasajeros(forzar = true)
                } else {
                    errorMessage = "No se pudo eliminar el pasajero."
                }

            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                errorMessage = "No se pudo eliminar. Revisa la conexión."
            } finally {
                eliminandoId = null
            }
        }
    }
}
