package com.example.capebe.util

import com.example.capebe.model.AsignacionApiModel
import com.example.capebe.model.PasajeroApiModel
import com.example.capebe.model.VueloApiModel
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.HttpException
import retrofit2.Response

// Datos de prueba compartidos.
object Datos {

    fun pasajero(
        id: Long? = 1,
        estado: String = "Firmado",
        firma: String = "F1:AA"
    ) = PasajeroApiModel(
        id = id,
        cedulaIdentidad = "11.111.111-1",
        nombreCompleto = "Ana Pérez",
        categoria = "Socio Club",
        peso = 70.0,
        estadoConsentimiento = estado,
        firma = firma
    )

    fun vuelo(id: Long? = 1) = VueloApiModel(
        id = id,
        matricula = "CC-ABC",
        modelo = "Cessna 172",
        piloto = "Juan Soto",
        tripulantes = 2,
        horometroInicial = 100.0,
        horometroFinal = 101.5,
        horasVueloConsumidas = 1.5
    )

    fun asignacion(pasajeroId: Long, vueloId: Long, id: Long? = null) =
        AsignacionApiModel(id = id, pasajeroId = pasajeroId, vueloId = vueloId)

    fun httpError(codigo: Int) =
        HttpException(Response.error<Any>(codigo, "".toResponseBody(null)))

    fun respuestaVacia(codigo: Int): Response<Unit> =
        if (codigo in 200..299) Response.success(codigo, Unit)
        else Response.error(codigo, "".toResponseBody(null))
}
