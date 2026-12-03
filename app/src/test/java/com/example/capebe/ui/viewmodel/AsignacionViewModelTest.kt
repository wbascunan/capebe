package com.example.capebe.ui.viewmodel

import com.example.capebe.data.repository.AsignacionRepository
import com.example.capebe.data.repository.PasajeroRepository
import com.example.capebe.data.repository.VueloRepository
import com.example.capebe.util.Datos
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

class AsignacionViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val pasajeros = mockk<PasajeroRepository>()
    private val vuelos = mockk<VueloRepository>()
    private val asignaciones = mockk<AsignacionRepository>()
    private val viewModel = AsignacionViewModel(pasajeros, vuelos, asignaciones)

    private fun datosServidor() {
        coEvery { pasajeros.listar() } returns listOf(
            Datos.pasajero(1), Datos.pasajero(2), Datos.pasajero(id = null)
        )
        coEvery { vuelos.listar() } returns listOf(Datos.vuelo(10), Datos.vuelo(id = null))
        coEvery { asignaciones.listar() } returns listOf(Datos.asignacion(1, 10))
    }

    @Test
    fun `cargarDatos muestra solo pasajeros sin vuelo asignado`() = runTest {
        datosServidor()

        viewModel.cargarDatos()

        assertEquals(listOf(2L), viewModel.pasajeros.map { it.id })
        assertEquals(listOf(10L), viewModel.vuelos.map { it.id })
        assertTrue(viewModel.datosCargados)
        assertNull(viewModel.errorConexion)
    }

    @Test
    fun `cargarDatos quita la seleccion si otro dispositivo asigno al pasajero`() = runTest {
        datosServidor()
        viewModel.seleccionarPasajero(1)

        viewModel.cargarDatos()

        assertNull(viewModel.uiState.pasajeroId)
    }

    @Test
    fun `cargarDatos mantiene una seleccion valida`() = runTest {
        datosServidor()
        viewModel.seleccionarPasajero(2)
        viewModel.seleccionarVuelo(10)

        viewModel.cargarDatos()

        assertEquals(2L, viewModel.uiState.pasajeroId)
        assertEquals(10L, viewModel.uiState.vueloId)
    }

    @Test
    fun `cargarDatos muestra error sin conexion`() = runTest {
        coEvery { pasajeros.listar() } throws IOException()

        viewModel.cargarDatos()

        assertFalse(viewModel.datosCargados)
        assertEquals("Sin conexión. Reintentando...", viewModel.errorConexion)
    }

    @Test
    fun `cargarDatos no repite una consulta en curso`() = runTest {
        coEvery { pasajeros.listar() } coAnswers { delay(1_000); emptyList() }
        coEvery { vuelos.listar() } returns emptyList()
        coEvery { asignaciones.listar() } returns emptyList()

        viewModel.cargarDatos()
        viewModel.cargarDatos()
        testScheduler.advanceUntilIdle()

        coVerify(exactly = 1) { pasajeros.listar() }
    }

    @Test
    fun `registrar exige pasajero y vuelo`() = runTest {
        viewModel.seleccionarPasajero(2)

        viewModel.registrarAsignacion {}

        assertEquals("Selecciona un pasajero y un vuelo.", viewModel.uiState.errorMessage)
        coVerify(exactly = 0) { asignaciones.crear(any(), any()) }
    }

    @Test
    fun `registrar guarda la asignacion y limpia el formulario`() = runTest {
        coEvery { asignaciones.crear(2, 10) } returns Datos.asignacion(2, 10, id = 5)
        viewModel.seleccionarPasajero(2)
        viewModel.seleccionarVuelo(10)
        var exito = false

        viewModel.registrarAsignacion { exito = true }

        assertTrue(exito)
        assertNull(viewModel.uiState.pasajeroId)
        assertNull(viewModel.uiState.vueloId)
        assertFalse(viewModel.guardando)
    }

    @Test
    fun `registrar avisa si el pasajero ya tiene vuelo`() = runTest {
        coEvery { asignaciones.crear(2, 10) } throws Datos.httpError(400)
        viewModel.seleccionarPasajero(2)
        viewModel.seleccionarVuelo(10)

        viewModel.registrarAsignacion {}

        assertEquals("El pasajero ya tiene un vuelo asignado.", viewModel.uiState.errorMessage)
    }

    @Test
    fun `registrar avisa error de conexion`() = runTest {
        coEvery { asignaciones.crear(2, 10) } throws IOException()
        viewModel.seleccionarPasajero(2)
        viewModel.seleccionarVuelo(10)

        viewModel.registrarAsignacion {}

        assertEquals(
            "No se pudo guardar. Revisa la conexión e intenta de nuevo.",
            viewModel.uiState.errorMessage
        )
    }

    @Test
    fun `registrar no duplica un guardado en curso`() = runTest {
        coEvery { asignaciones.crear(2, 10) } coAnswers {
            delay(1_000); Datos.asignacion(2, 10)
        }
        viewModel.seleccionarPasajero(2)
        viewModel.seleccionarVuelo(10)

        viewModel.registrarAsignacion {}
        assertTrue(viewModel.guardando)
        viewModel.registrarAsignacion {}
        testScheduler.advanceUntilIdle()

        coVerify(exactly = 1) { asignaciones.crear(2, 10) }
    }
}
