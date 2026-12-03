package com.example.capebe.data.repository

import com.example.capebe.data.api.AsignacionApi
import com.example.capebe.data.api.RetrofitAsignacion
import com.example.capebe.model.AsignacionApiModel

// Acceso a las asignaciones pasajero-vuelo del microservicio (Render).
class AsignacionRepository(
    private val api: AsignacionApi = RetrofitAsignacion.api
) {

    suspend fun listar(): List<AsignacionApiModel> = api.listar()

    suspend fun crear(pasajeroId: Long, vueloId: Long): AsignacionApiModel =
        api.crear(AsignacionApiModel(pasajeroId = pasajeroId, vueloId = vueloId))

    // true si se borraron o si el pasajero no tenia asignaciones.
    suspend fun eliminarPorPasajero(pasajeroId: Long): Boolean {
        val respuesta = api.eliminarPorPasajero(pasajeroId)
        return respuesta.isSuccessful || respuesta.code() == 404
    }
}
