package com.example.capebe.model

/**
 * Pasajero ingresado en "Registrar pasajero" que todavia no se envia
 * al servidor. Se guarda en Render recien al firmar el consentimiento,
 * porque el backend no permite modificar un pasajero ya creado.
 */
object PasajeroPendiente {
    var datos: PasajeroApiModel? = null
}
