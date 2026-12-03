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

class ResumenOperacionalViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val pasajeros = mockk<PasajeroRepository>()
    private val vuelos = mockk<VueloRepository>()
    private val asignaciones = mockk<AsignacionRepository>()
    private val viewModel = ResumenOperacionalViewModel(pasajeros, vuelos, asignaciones)

    @Test
    fun `cargarResumen calcula los totales`() = runTest {
        coEvery { pasajeros.listar() } returns listOf(
            Datos.pasajero(1, estado = "Firmado"),
            Datos.pasajero(2, estado = "Pendiente"),
            Datos.pasajero(3, estado = "Firmado")
        )
        coEvery { vuelos.listar() } returns listOf(Datos.vuelo(10))
        coEvery { asignaciones.listar() } returns listOf(
            Datos.asignacion(1, 10),
            Datos.asignacion(2, 10),
            Datos.asignacion(99, 10), // pasajero eliminado
            Datos.asignacion(3, 77)   // vuelo inexistente
        )

        viewModel.cargarResumen()

        assertEquals(3, viewModel.totalPasajeros)
        assertEquals(2, viewModel.consentimientosFirmados)
        assertEquals(1, viewModel.totalVuelos)
        assertEquals(2, viewModel.totalAsignaciones)
        assertTrue(viewModel.resumenCargado)
        assertNull(viewModel.errorMessage)
    }

    @Test
    fun `cargarResumen muestra error sin conexion`() = runTest {
        coEvery { pasajeros.listar() } throws IOException()

        viewModel.cargarResumen()

        assertFalse(viewModel.resumenCargado)
        assertEquals("Sin conexión. Reintentando...", viewModel.errorMessage)
    }

    @Test
    fun `cargarResumen no repite una consulta en curso`() = runTest {
        coEvery { pasajeros.listar() } coAnswers { delay(1_000); emptyList() }
        coEvery { vuelos.listar() } returns emptyList()
        coEvery { asignaciones.listar() } returns emptyList()

        viewModel.cargarResumen()
        viewModel.cargarResumen()
        testScheduler.advanceUntilIdle()

        coVerify(exactly = 1) { pasajeros.listar() }
    }
}
