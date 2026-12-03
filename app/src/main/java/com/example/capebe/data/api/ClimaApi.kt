package com.example.capebe.data.api

import com.example.capebe.model.ClimaApiModel
import retrofit2.http.GET
import retrofit2.http.Query

// API externa Open-Meteo (https://open-meteo.com): clima actual.
// No requiere clave de acceso.
interface ClimaApi {

    @GET("v1/forecast")
    suspend fun climaActual(
        @Query("latitude") latitud: Double,
        @Query("longitude") longitud: Double,
        @Query("current") variables: String =
            "temperature_2m,wind_speed_10m,wind_gusts_10m,wind_direction_10m,weather_code",
        @Query("timezone") zonaHoraria: String = "auto"
    ): ClimaApiModel
}
