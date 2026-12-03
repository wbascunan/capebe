package com.example.capebe.model

import androidx.compose.ui.geometry.Offset

/**
 * Convierte los trazos de la firma en un texto corto para guardarlo
 * en el backend (el campo "firma" admite hasta 255 caracteres).
 *
 * Formato: "F1:" + trazos separados por "|". Cada punto usa 2 caracteres
 * (x, y) en una grilla de 64x64 que conserva la proporcion del dibujo.
 */
object FirmaCodec {

    private const val PREFIJO = "F1:"
    private const val MAX_LARGO = 255
    private const val GRILLA = 63f
    private const val ALFABETO =
        "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789-_"

    fun codificar(puntos: List<Offset?>): String {
        val validos = puntos.filterNotNull()
        if (validos.isEmpty()) return ""

        val minX = validos.minOf { it.x }
        val minY = validos.minOf { it.y }
        val ancho = validos.maxOf { it.x } - minX
        val alto = validos.maxOf { it.y } - minY
        val escala = GRILLA / maxOf(ancho, alto, 1f)

        // Separar en trazos y pasar cada punto a la grilla.
        val trazos = mutableListOf<MutableList<Pair<Int, Int>>>()
        var actual = mutableListOf<Pair<Int, Int>>()
        for (p in puntos) {
            if (p == null) {
                if (actual.isNotEmpty()) trazos.add(actual)
                actual = mutableListOf()
            } else {
                val celda = Pair(
                    ((p.x - minX) * escala).toInt().coerceIn(0, 63),
                    ((p.y - minY) * escala).toInt().coerceIn(0, 63)
                )
                if (actual.lastOrNull() != celda) actual.add(celda)
            }
        }
        if (actual.isNotEmpty()) trazos.add(actual)

        // Si no cabe, tomar uno de cada "paso" puntos en cada trazo.
        var paso = 1
        var texto = armar(trazos, paso)
        while (texto.length > MAX_LARGO && paso < 64) {
            paso++
            texto = armar(trazos, paso)
        }
        return texto.take(MAX_LARGO)
    }

    private fun armar(
        trazos: List<List<Pair<Int, Int>>>,
        paso: Int
    ): String {
        val partes = trazos.map { trazo ->
            val elegidos = trazo.filterIndexed { i, _ ->
                i % paso == 0 || i == trazo.lastIndex
            }
            elegidos.joinToString("") { (x, y) ->
                "${ALFABETO[x]}${ALFABETO[y]}"
            }
        }
        return PREFIJO + partes.joinToString("|")
    }
}
