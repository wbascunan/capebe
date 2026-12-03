package com.example.capebe.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.capebe.data.api.RetrofitAsignacion
import com.example.capebe.data.api.RetrofitPasajero
import com.example.capebe.data.api.RetrofitVuelo
import com.example.capebe.model.AsignacionApiModel
import com.example.capebe.model.AsignacionModel
import com.example.capebe.model.PasajeroApiModel
import com.example.capebe.model.VueloApiModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import retrofit2.HttpException

class AsignacionViewModel : ViewModel() {

    var uiState by mutableStateOf(AsignacionModel())
        private set

    // Pasajeros que todavia no tienen vuelo asignado.
    var pasajeros by mutableStateOf<List<PasajeroApiModel>>(emptyList())
        private set

    var vuelos by mutableStateOf<List<VueloApiModel>>(emptyList())
        private set

    var datosCargados by mutableStateOf(false)
        private set

    var errorConexion by mutableStateOf<String?>(null)
        private set

    var guardando by mutableStateOf(false)
        private set

    private var cargaJob: Job? = null

    // GET a Render. Se llama al abrir la pantalla y cada pocos segundos.
    fun cargarDatos() {
        if (cargaJob?.isActive == true) return

        cargaJob = viewModelScope.launch {
            try {
                val todos = RetrofitPasajero.api.listar()
                val listaVuelos = RetrofitVuelo.api.listar()
                val asignaciones = RetrofitAsignacion.api.listar()

                pasajeros = todos.filter { p ->
                    p.id != null && asignaciones.none { it.pasajeroId == p.id }
                }
                vuelos = listaVuelos.filter { it.id != null }

                // Si otro dispositivo asigno al pasajero elegido, quitarlo.
                if (pasajeros.none { it.id == uiState.pasajeroId }) {
                    uiState = uiState.copy(pasajeroId = null)
                }

                errorConexion = null
                datosCargados = true
            } catch (e: Exception) {
                errorConexion = "Sin conexión. Reintentando..."
            }
        }
    }

    fun seleccionarPasajero(id: Long) {
        uiState = uiState.copy(
            pasajeroId = id,
            errorMessage = null
        )
    }

    fun seleccionarVuelo(id: Long) {
        uiState = uiState.copy(
            vueloId = id,
            errorMessage = null
        )
    }

    fun registrarAsignacion(onSuccess: () -> Unit) {

        val pasajeroId = uiState.pasajeroId
        val vueloId = uiState.vueloId

        if (pasajeroId == null || vueloId == null) {
            uiState = uiState.copy(
                errorMessage = "Selecciona un pasajero y un vuelo."
            )
            return
        }

        if (guardando) return

        viewModelScope.launch {
            guardando = true

            try {
                // POST a Render. El backend rechaza (400) si el pasajero
                // ya fue asignado, incluso desde otro dispositivo.
                RetrofitAsignacion.api.crear(
                    AsignacionApiModel(
                        pasajeroId = pasajeroId,
                        vueloId = vueloId
                    )
                )

                uiState = AsignacionModel()
                onSuccess()

            } catch (e: Exception) {
                uiState = uiState.copy(
                    errorMessage = if (e is HttpException && e.code() == 400)
                        "El pasajero ya tiene un vuelo asignado."
                    else
                        "No se pudo guardar. " +
                                "Revisa la conexión e intenta de nuevo."
                )
            } finally {
                guardando = false
            }
        }
    }
}
