package com.example.capebe.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.capebe.data.repository.PasajeroRepository
import com.example.capebe.model.PasajeroApiModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import retrofit2.HttpException

class EditarPasajeroViewModel(
    private val repository: PasajeroRepository = PasajeroRepository()
) : ViewModel() {

    // Pasajero tal como esta en el servidor (conserva firma y estado).
    private var original: PasajeroApiModel? = null

    var cedula by mutableStateOf("")
    var nombre by mutableStateOf("")
    var categoria by mutableStateOf("Socio Club")
    var peso by mutableStateOf("")

    var cargado by mutableStateOf(false)
        private set

    // true si otro dispositivo elimino al pasajero.
    var noExiste by mutableStateOf(false)
        private set

    var guardando by mutableStateOf(false)
        private set

    var errorMessage by mutableStateOf<String?>(null)
        private set

    fun cargar(id: Long) {
        if (cargado) return

        viewModelScope.launch {
            try {
                val p = repository.obtener(id)
                original = p
                cedula = p.cedulaIdentidad
                nombre = p.nombreCompleto
                categoria = p.categoria
                peso = p.peso.toString()
                errorMessage = null
                cargado = true
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                if (e.code() == 404) noExiste = true
                else errorMessage = "No se pudo cargar el pasajero."
            } catch (e: Exception) {
                errorMessage = "Sin conexión. Intenta de nuevo."
            }
        }
    }

    fun guardar(onExito: () -> Unit) {
        val base = original ?: return
        val id = base.id ?: return
        val kg = peso.replace(",", ".").toDoubleOrNull()

        if (cedula.isBlank() || nombre.isBlank() ||
            kg == null || !kg.isFinite() || kg <= 0
        ) {
            errorMessage = "Revisa los datos: todos los campos son obligatorios " +
                    "y el peso debe ser mayor a 0 kg."
            return
        }

        if (guardando) return

        viewModelScope.launch {
            guardando = true
            errorMessage = null

            try {
                // PUT a Render: el cambio llega a todos los dispositivos.
                // La firma no se reenvia; el servidor conserva la actual.
                repository.actualizar(
                    id,
                    base.copy(
                        cedulaIdentidad = cedula.trim(),
                        nombreCompleto = nombre.trim(),
                        categoria = categoria,
                        peso = kg,
                        firma = ""
                    )
                )
                onExito()
            } catch (e: CancellationException) {
                throw e
            } catch (e: HttpException) {
                if (e.code() == 404) noExiste = true
                else errorMessage = "No se pudieron guardar los cambios."
            } catch (e: Exception) {
                errorMessage = "No se pudieron guardar los cambios. Revisa la conexión."
            } finally {
                guardando = false
            }
        }
    }
}
