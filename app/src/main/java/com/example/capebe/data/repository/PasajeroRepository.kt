package com.example.capebe.data.repository

import com.example.capebe.data.api.PasajeroApi
import com.example.capebe.data.api.RetrofitPasajero
import com.example.capebe.model.PasajeroApiModel

// Acceso a los pasajeros guardados en el microservicio (Render).
class PasajeroRepository(
    private val api: PasajeroApi = RetrofitPasajero.api
) {

    // Lista ordenada por ID (orden de registro).
    suspend fun listar(): List<PasajeroApiModel> =
        api.listar().sortedBy { it.id }

    suspend fun obtener(id: Long): PasajeroApiModel = api.obtener(id)

    suspend fun crear(pasajero: PasajeroApiModel): PasajeroApiModel =
        api.crear(pasajero)

    suspend fun actualizar(id: Long, pasajero: PasajeroApiModel): PasajeroApiModel =
        api.actualizar(id, pasajero)

    // true si se elimino o si ya no existia (otro dispositivo lo borro).
    suspend fun eliminar(id: Long): Boolean {
        val respuesta = api.eliminar(id)
        return respuesta.isSuccessful || respuesta.code() == 404
    }
}
