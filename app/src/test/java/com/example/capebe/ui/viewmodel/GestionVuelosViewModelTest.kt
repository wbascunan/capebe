package com.example.capebe.ui.viewmodel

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

class GestionVuelosViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repository = mockk<VueloRepository>()
    private val viewModel = GestionVuelosViewModel(repository)

    @Test
    fun `cargarVuelos muestra la lista`() = runTest {
        coEvery { repository.listar() } returns listOf(Datos.vuelo(1))

        viewModel.cargarVuelos()

        assertEquals(1, viewModel.vuelos.size)
        assertTrue(viewModel.consultaRealizada)
        assertNull(viewModel.errorMessage)
    }

    @Test
    fun `cargarVuelos muestra error sin conexion`() = runTest {
        coEvery { repository.listar() } throws IOException()

        viewModel.cargarVuelos()

        assertFalse(viewModel.consultaRealizada)
        assertEquals("Sin conexión. Reintentando...", viewModel.errorMessage)
    }

    @Test
    fun `cargarVuelos no repite una consulta en curso`() = runTest {
        coEvery { repository.listar() } coAnswers { delay(1_000); emptyList() }

        viewModel.cargarVuelos()
        viewModel.cargarVuelos()
        testScheduler.advanceUntilIdle()

        coVerify(exactly = 1) { repository.listar() }
    }
}
