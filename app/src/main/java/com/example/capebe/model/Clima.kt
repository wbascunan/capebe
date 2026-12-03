package com.example.capebe.model

// Lugar de operación con sus coordenadas.
data class Ubicacion(
    val nombre: String,
    val latitud: Double,
    val longitud: Double
)

enum class CondicionVuelo(val texto: String) {
    FAVORABLE("Condiciones favorables"),
    PRECAUCION("Volar con precaución"),
    NO_RECOMENDADO("Vuelo no recomendado")
}

// Clima ya interpretado para mostrar en la app.
data class Clima(
    val ubicacion: String,
    val hora: String,
    val temperatura: Double,
    val viento: Double,
    val rafagas: Double,
    val direccionViento: String,
    val descripcion: String,
    val condicion: CondicionVuelo
)
