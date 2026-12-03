package com.example.capebe.data.repository

import com.example.capebe.data.api.ClimaApi
import com.example.capebe.model.ClimaActualApi
import com.example.capebe.model.ClimaApiModel
import com.example.capebe.model.CondicionVuelo
import com.example.capebe.model.Ubicacion
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class ClimaRepositoryTest {

    private val api = mockk<ClimaApi>()
    private val repository = ClimaRepository(api)
    private val santiago = Ubicacion("Santiago", -33.45, -70.66)

    @Test
    fun `obtenerClima convierte la respuesta de Open-Meteo`() = runTest {
        coEvery { api.climaActual(-33.45, -70.66, any(), any()) } returns ClimaApiModel(
            ClimaActualApi(
                time = "2026-12-03T10:30",
                temperatura = 18.4,
                viento = 12.0,
                rafagas = 20.0,
                direccionViento = 180,
                codigo = 0
            )
        )

        val clima = repository.obtenerClima(santiago)

        assertEquals("Santiago", clima.ubicacion)
        assertEquals("10:30", clima.hora)
        assertEquals(18.4, clima.temperatura, 0.0)
        assertEquals("S", clima.direccionViento)
        assertEquals("Despejado", clima.descripcion)
        assertEquals(CondicionVuelo.FAVORABLE, clima.condicion)
    }

    @Test
    fun `obtenerClima usa valores por defecto si faltan datos`() = runTest {
        coEvery { api.climaActual(any(), any(), any(), any()) } returns
                ClimaApiModel(ClimaActualApi(viento = 25.0))

        val clima = repository.obtenerClima(santiago)

        assertEquals("", clima.hora)
        assertEquals(0.0, clima.temperatura, 0.0)
        assertEquals(25.0, clima.rafagas, 0.0)
        assertEquals("N", clima.direccionViento)
        assertEquals(CondicionVuelo.PRECAUCION, clima.condicion)
    }

    @Test(expected = IllegalStateException::class)
    fun `obtenerClima falla si la respuesta no trae clima actual`() = runTest {
        coEvery { api.climaActual(any(), any(), any(), any()) } returns ClimaApiModel(null)

        repository.obtenerClima(santiago)
    }

    @Test
    fun `evaluarCondicion clasifica viento y tormentas`() {
        assertEquals(CondicionVuelo.FAVORABLE, ClimaRepository.evaluarCondicion(10.0, 15.0, 1))
        assertEquals(CondicionVuelo.PRECAUCION, ClimaRepository.evaluarCondicion(22.0, 25.0, 1))
        assertEquals(CondicionVuelo.PRECAUCION, ClimaRepository.evaluarCondicion(10.0, 32.0, 1))
        assertEquals(CondicionVuelo.PRECAUCION, ClimaRepository.evaluarCondicion(5.0, 5.0, 63))
        assertEquals(CondicionVuelo.NO_RECOMENDADO, ClimaRepository.evaluarCondicion(31.0, 35.0, 0))
        assertEquals(CondicionVuelo.NO_RECOMENDADO, ClimaRepository.evaluarCondicion(10.0, 45.0, 0))
        assertEquals(CondicionVuelo.NO_RECOMENDADO, ClimaRepository.evaluarCondicion(5.0, 5.0, 95))
    }

    @Test
    fun `direccionCardinal convierte grados en puntos cardinales`() {
        assertEquals("N", ClimaRepository.direccionCardinal(0))
        assertEquals("NE", ClimaRepository.direccionCardinal(45))
        assertEquals("E", ClimaRepository.direccionCardinal(90))
        assertEquals("SO", ClimaRepository.direccionCardinal(225))
        assertEquals("NO", ClimaRepository.direccionCardinal(315))
        assertEquals("N", ClimaRepository.direccionCardinal(350))
        assertEquals("O", ClimaRepository.direccionCardinal(-90))
    }

    @Test
    fun `describir traduce los codigos WMO`() {
        val casos = mapOf(
            0 to "Despejado", 2 to "Parcialmente nublado", 3 to "Nublado",
            45 to "Niebla", 53 to "Llovizna", 63 to "Lluvia", 73 to "Nieve",
            81 to "Chubascos", 85 to "Chubascos de nieve", 96 to "Tormenta eléctrica",
            42 to "Sin información"
        )
        casos.forEach { (codigo, texto) ->
            assertEquals(texto, ClimaRepository.describir(codigo))
        }
    }

    @Test
    fun `hay ubicaciones predefinidas`() {
        assertEquals("Santiago", ClimaRepository.UBICACIONES.first().nombre)
    }
}
