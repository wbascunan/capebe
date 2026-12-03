package com.example.capebe.model

import com.google.gson.annotations.SerializedName

// Respuesta de Open-Meteo (API externa).
data class ClimaApiModel(
    val current: ClimaActualApi? = null
)

data class ClimaActualApi(
    val time: String? = null,
    @SerializedName("temperature_2m") val temperatura: Double? = null,
    @SerializedName("wind_speed_10m") val viento: Double? = null,
    @SerializedName("wind_gusts_10m") val rafagas: Double? = null,
    @SerializedName("wind_direction_10m") val direccionViento: Int? = null,
    @SerializedName("weather_code") val codigo: Int? = null
)
