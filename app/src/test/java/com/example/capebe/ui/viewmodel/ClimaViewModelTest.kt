package com.example.capebe.ui.viewmodel

import com.example.capebe.data.repository.ClimaRepository
import com.example.capebe.model.Clima
import com.example.capebe.model.CondicionVuelo
import com.example.capebe.model.Ubicacion
import com.example.capebe.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.delay
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import java.io.IOException

class ClimaViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repository = mockk<ClimaRepository>()
    private val viewModel = ClimaViewModel(repository)

    private fun clima(lugar: String) = Clima(
        ubicacion = lugar, hora = "10:00", temperatura = 18.0, viento = 10.0,
        rafagas = 15.0, direccionViento = "S", descripcion = "Despejado",
        condicion = CondicionVuelo.FAVORABLE
    )

    @Test
    fun `parte con la primera ubicacion`() {
        assertEquals("Santiago", viewModel.ubicacion.nombre)
        assertTrue(viewModel.ubicaciones.size > 1)
    }

    @Test
    fun `cargar muestra el clima de la ubicacion`() = runTest {
        coEvery { repository.obtenerClima(viewModel.ubicacion) } returns clima("Santiago")

        viewModel.cargar()

        assertEquals("Santiago", viewModel.clima!!.ubicacion)
        assertFalse(viewModel.cargando)
        assertNull(viewModel.errorMessage)
    }

    @Test
    fun `cargar informa error de conexion`() = runTest {
        coEvery { repository.obtenerClima(any()) } throws IOException()

        viewModel.cargar()

        assertNull(viewModel.clima)
        assertEquals("No se pudo obtener el clima. Revisa la conexión.", viewModel.errorMessage)
    }

    @Test
    fun `cambiar de ubicacion consulta de nuevo`() = runTest {
        val valparaiso = viewModel.ubicaciones[1]
        coEvery { repository.obtenerClima(any()) } answers { clima(firstArg<Ubicacion>().nombre) }

        viewModel.seleccionarUbicacion(valparaiso)

        assertEquals(valparaiso, viewModel.ubicacion)
        assertEquals(valparaiso.nombre, viewModel.clima!!.ubicacion)
    }

    @Test
    fun `elegir la misma ubicacion no consulta`() = runTest {
        viewModel.seleccionarUbicacion(viewModel.ubicacion)

        coVerify(exactly = 0) { repository.obtenerClima(any()) }
    }

    @Test
    fun `cargar no repite una consulta en curso salvo que se fuerce`() = runTest {
        coEvery { repository.obtenerClima(any()) } coAnswers { delay(1_000); clima("Santiago") }

        viewModel.cargar()
        viewModel.cargar()
        assertTrue(viewModel.cargando)
        viewModel.cargar(forzar = true)
        testScheduler.advanceUntilIdle()

        coVerify(exactly = 2) { repository.obtenerClima(any()) }
        assertFalse(viewModel.cargando)
    }
}
