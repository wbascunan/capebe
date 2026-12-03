package com.example.capebe.ui.viewmodel

import androidx.arch.core.executor.testing.InstantTaskExecutorRule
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

class VueloApiViewModelTest {

    @get:Rule
    val liveDataRule = InstantTaskExecutorRule()

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repository = mockk<VueloRepository>()
    private val viewModel = VueloApiViewModel(repository)

    @Test
    fun `cargar publica los vuelos`() = runTest {
        coEvery { repository.listar() } returns listOf(Datos.vuelo(1))

        viewModel.cargar()

        assertEquals(1, viewModel.vuelos.value!!.size)
        assertNull(viewModel.error.value)
    }

    @Test
    fun `un error de carga se limpia al recuperar la conexion`() = runTest {
        coEvery { repository.listar() } throws IOException("sin red") andThen emptyList()

        viewModel.cargar()
        assertEquals("sin red", viewModel.error.value)

        viewModel.cargar()
        assertNull(viewModel.error.value)
    }

    @Test
    fun `un error sin mensaje usa un texto por defecto`() = runTest {
        coEvery { repository.listar() } throws IOException()

        viewModel.cargar()

        assertEquals("Error al cargar vuelos", viewModel.error.value)
    }

    @Test
    fun `cargar no repite una consulta en curso salvo que se fuerce`() = runTest {
        coEvery { repository.listar() } coAnswers { delay(1_000); emptyList() }

        viewModel.cargar()
        viewModel.cargar()
        viewModel.cargar(forzar = true)
        testScheduler.advanceUntilIdle()

        coVerify(exactly = 2) { repository.listar() }
    }

    @Test
    fun `crear guarda y recarga la lista`() = runTest {
        val vuelo = Datos.vuelo(id = null)
        coEvery { repository.crear(vuelo) } returns vuelo.copy(id = 1)
        coEvery { repository.listar() } returns listOf(vuelo.copy(id = 1))
        var exito = false

        viewModel.crear(vuelo) { exito = true }

        assertTrue(exito)
        assertFalse(viewModel.guardando.value!!)
        assertEquals(1, viewModel.vuelos.value!!.size)
    }

    @Test
    fun `crear informa el error y no lo borra la siguiente carga`() = runTest {
        coEvery { repository.crear(any()) } throws IOException()
        coEvery { repository.listar() } returns emptyList()

        viewModel.crear(Datos.vuelo()) {}
        assertEquals("Error al guardar vuelo", viewModel.error.value)

        viewModel.cargar()
        assertEquals("Error al guardar vuelo", viewModel.error.value)
    }
}
