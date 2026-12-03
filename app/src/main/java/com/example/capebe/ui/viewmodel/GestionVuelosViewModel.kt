package com.example.capebe.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.capebe.data.repository.VueloRepository
import com.example.capebe.model.VueloApiModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class GestionVuelosViewModel(
    private val repository: VueloRepository = VueloRepository()
) : ViewModel() {

    var vuelos by mutableStateOf<List<VueloApiModel>>(emptyList())
        private set

    var consultaRealizada by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    private var cargaJob: Job? = null

    // GET a Render: vuelos compartidos por todos los dispositivos.
    // Se llama al abrir la pantalla y cada pocos segundos (AutoRefresh).
    fun cargarVuelos() {
        if (cargaJob?.isActive == true) return

        cargaJob = viewModelScope.launch {
            try {
                vuelos = repository.listar()
                errorMessage = null
                consultaRealizada = true
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                errorMessage = "Sin conexión. Reintentando..."
            }
        }
    }
}
