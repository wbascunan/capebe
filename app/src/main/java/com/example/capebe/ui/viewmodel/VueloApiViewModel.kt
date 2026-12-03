package com.example.capebe.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope

import com.example.capebe.data.repository.VueloRepository
import com.example.capebe.model.VueloApiModel

import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch

class VueloApiViewModel(
    private val repository: VueloRepository = VueloRepository()
) : ViewModel() {

    private val _vuelos = MutableLiveData<List<VueloApiModel>>(emptyList())
    val vuelos: LiveData<List<VueloApiModel>> = _vuelos

    private val _error = MutableLiveData<String?>(null)
    val error: LiveData<String?> = _error

    private val _guardando = MutableLiveData(false)
    val guardando: LiveData<Boolean> = _guardando

    // Consulta en curso (evita repetirla si el refresco llega antes).
    private var cargaJob: Job? = null

    // true si el error visible vino de una consulta (GET) y no de un guardado.
    private var errorDeCarga = false

    // GET: cargar vuelos desde PostgreSQL.
    // Se llama al abrir la pantalla y cada pocos segundos (AutoRefresh).
    // forzar = true reinicia la consulta (por ejemplo, despues de guardar).
    fun cargar(forzar: Boolean = false) {
        if (cargaJob?.isActive == true) {
            if (!forzar) return
            cargaJob?.cancel()
        }

        cargaJob = viewModelScope.launch {
            try {
                _vuelos.value = repository.listar()

                // Solo limpiar errores de conexion, no los de un guardado.
                if (errorDeCarga) {
                    _error.value = null
                    errorDeCarga = false
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _error.value = e.message ?: "Error al cargar vuelos"
                errorDeCarga = true
            }
        }
    }

    // POST: registrar un vuelo.
    fun crear(vuelo: VueloApiModel, onExito: () -> Unit) {
        viewModelScope.launch {
            _guardando.value = true
            _error.value = null
            errorDeCarga = false

            try {
                repository.crear(vuelo)
                cargar(forzar = true)
                onExito()
            } catch (e: Exception) {
                _error.value = e.message ?: "Error al guardar vuelo"
            } finally {
                _guardando.value = false
            }
        }
    }
}
