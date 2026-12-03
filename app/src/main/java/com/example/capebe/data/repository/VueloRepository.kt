package com.example.capebe.data.repository

import com.example.capebe.data.api.RetrofitVuelo
import com.example.capebe.data.api.VueloApi
import com.example.capebe.model.VueloApiModel

// Acceso a los vuelos guardados en el microservicio (Render).
class VueloRepository(
    private val api: VueloApi = RetrofitVuelo.api
) {

    suspend fun listar(): List<VueloApiModel> =
        api.listar().sortedBy { it.id }

    suspend fun obtener(id: Long): VueloApiModel = api.obtener(id)

    suspend fun crear(vuelo: VueloApiModel): VueloApiModel = api.crear(vuelo)
}
