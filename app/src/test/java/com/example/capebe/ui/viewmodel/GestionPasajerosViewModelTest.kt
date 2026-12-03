package com.example.capebe.ui.viewmodel

import com.example.capebe.data.repository.AsignacionRepository
import com.example.capebe.data.repository.PasajeroRepository
import com.example.capebe.util.Datos
import com.example.capebe.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.coVerifyOrder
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

class GestionPasajerosViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val pasajeros = mockk<PasajeroRepository>()
    private val asignaciones = mockk<AsignacionRepository>()
    private val viewModel = GestionPasajerosViewModel(pasajeros, asignaciones)

    @Test
    fun `cargarPasajeros muestra la lista del servidor`() = runTest {
        coEvery { pasajeros.listar() } returns listOf(Datos.pasajero(1), Datos.pasajero(2))

        viewModel.cargarPasajeros()

        assertEquals(2, viewModel.pasajeros.size)
        assertTrue(viewModel.consultaRealizada)
        assertNull(viewModel.errorMessage)
    }

    @Test
    fun `cargarPasajeros muestra error sin conexion`() = runTest {
        coEvery { pasajeros.listar() } throws IOException()

        viewModel.cargarPasajeros()

        assertFalse(viewModel.consultaRealizada)
        assertEquals("Sin conexión. Reintentando...", viewModel.errorMessage)
    }

    @Test
    fun `cargarPasajeros no repite una consulta en curso`() = runTest {
        coEvery { pasajeros.listar() } coAnswers { delay(1_000); emptyList() }

        viewModel.cargarPasajeros()
        viewModel.cargarPasajeros()
        testScheduler.advanceUntilIdle()

        coVerify(exactly = 1) { pasajeros.listar() }
    }

    @Test
    fun `cargarPasajeros forzado reinicia la consulta`() = runTest {
        coEvery { pasajeros.listar() } coAnswers { delay(1_000); emptyList() }

        viewModel.cargarPasajeros()
        viewModel.cargarPasajeros(forzar = true)
        testScheduler.advanceUntilIdle()

        coVerify(exactly = 2) { pasajeros.listar() }
        assertTrue(viewModel.consultaRealizada)
    }

    @Test
    fun `eliminar borra asignaciones y luego al pasajero`() = runTest {
        val ana = Datos.pasajero(1)
        coEvery { pasajeros.listar() } returns listOf(ana) andThen emptyList()
        coEvery { asignaciones.eliminarPorPasajero(1) } returns true
        coEvery { pasajeros.eliminar(1) } returns true
        viewModel.cargarPasajeros()
        var exito = false

        viewModel.eliminar(ana) { exito = true }

        assertTrue(exito)
        assertTrue(viewModel.pasajeros.isEmpty())
        assertNull(viewModel.eliminandoId)
        coVerifyOrder {
            asignaciones.eliminarPorPasajero(1)
            pasajeros.eliminar(1)
        }
    }

    @Test
    fun `eliminar informa si el servidor lo rechaza`() = runTest {
        coEvery { pasajeros.listar() } returns listOf(Datos.pasajero(1))
        coEvery { asignaciones.eliminarPorPasajero(1) } returns true
        coEvery { pasajeros.eliminar(1) } returns false
        var exito = false

        viewModel.eliminar(Datos.pasajero(1)) { exito = true }

        assertFalse(exito)
        assertEquals("No se pudo eliminar el pasajero.", viewModel.errorMessage)
    }

    @Test
    fun `eliminar informa error de conexion`() = runTest {
        coEvery { asignaciones.eliminarPorPasajero(1) } throws IOException()

        viewModel.eliminar(Datos.pasajero(1)) {}

        assertEquals("No se pudo eliminar. Revisa la conexión.", viewModel.errorMessage)
        assertNull(viewModel.eliminandoId)
    }

    @Test
    fun `eliminar ignora pasajeros sin id o una eliminacion en curso`() = runTest {
        coEvery { asignaciones.eliminarPorPasajero(any()) } coAnswers { delay(1_000); true }
        coEvery { pasajeros.eliminar(any()) } returns true
        coEvery { pasajeros.listar() } returns emptyList()

        viewModel.eliminar(Datos.pasajero(id = null)) {}
        viewModel.eliminar(Datos.pasajero(1)) {}
        assertEquals(1L, viewModel.eliminandoId)
        viewModel.eliminar(Datos.pasajero(2)) {}
        testScheduler.advanceUntilIdle()

        coVerify(exactly = 1) { asignaciones.eliminarPorPasajero(any()) }
    }
}
