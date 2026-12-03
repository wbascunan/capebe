package com.example.capebe.ui.viewmodel

import com.example.capebe.data.repository.PasajeroRepository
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

class EditarPasajeroViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repository = mockk<PasajeroRepository>()
    private val viewModel = EditarPasajeroViewModel(repository)

    private fun cargarAna() {
        coEvery { repository.obtener(1) } returns Datos.pasajero(1)
        viewModel.cargar(1)
    }

    @Test
    fun `cargar completa el formulario`() = runTest {
        cargarAna()

        assertTrue(viewModel.cargado)
        assertEquals("Ana Pérez", viewModel.nombre)
        assertEquals("11.111.111-1", viewModel.cedula)
        assertEquals("Socio Club", viewModel.categoria)
        assertEquals("70.0", viewModel.peso)
    }

    @Test
    fun `cargar solo consulta una vez`() = runTest {
        cargarAna()
        viewModel.cargar(1)

        coVerify(exactly = 1) { repository.obtener(1) }
    }

    @Test
    fun `cargar detecta pasajero eliminado`() = runTest {
        coEvery { repository.obtener(1) } throws Datos.httpError(404)

        viewModel.cargar(1)

        assertTrue(viewModel.noExiste)
    }

    @Test
    fun `cargar informa error del servidor`() = runTest {
        coEvery { repository.obtener(1) } throws Datos.httpError(500)

        viewModel.cargar(1)

        assertFalse(viewModel.noExiste)
        assertEquals("No se pudo cargar el pasajero.", viewModel.errorMessage)
    }

    @Test
    fun `cargar informa error de conexion`() = runTest {
        coEvery { repository.obtener(1) } throws IOException()

        viewModel.cargar(1)

        assertEquals("Sin conexión. Intenta de nuevo.", viewModel.errorMessage)
    }

    @Test
    fun `guardar sin datos cargados no hace nada`() = runTest {
        viewModel.guardar {}

        coVerify(exactly = 0) { repository.actualizar(any(), any()) }
    }

    @Test
    fun `guardar valida campos y peso`() = runTest {
        cargarAna()
        viewModel.peso = "0"

        viewModel.guardar {}

        assertTrue(viewModel.errorMessage!!.startsWith("Revisa los datos"))
        coVerify(exactly = 0) { repository.actualizar(any(), any()) }
    }

    @Test
    fun `guardar envia los cambios sin reenviar la firma`() = runTest {
        cargarAna()
        coEvery { repository.actualizar(1, any()) } answers { secondArg() }
        viewModel.nombre = "  Ana María Pérez "
        viewModel.peso = "72,5"
        var exito = false

        viewModel.guardar { exito = true }

        assertTrue(exito)
        assertFalse(viewModel.guardando)
        coVerify {
            repository.actualizar(1, match {
                it.nombreCompleto == "Ana María Pérez" && it.peso == 72.5 &&
                        it.firma == "" && it.estadoConsentimiento == "Firmado"
            })
        }
    }

    @Test
    fun `guardar detecta pasajero eliminado por otro dispositivo`() = runTest {
        cargarAna()
        coEvery { repository.actualizar(1, any()) } throws Datos.httpError(404)

        viewModel.guardar {}

        assertTrue(viewModel.noExiste)
    }

    @Test
    fun `guardar informa error del servidor`() = runTest {
        cargarAna()
        coEvery { repository.actualizar(1, any()) } throws Datos.httpError(500)

        viewModel.guardar {}

        assertEquals("No se pudieron guardar los cambios.", viewModel.errorMessage)
    }

    @Test
    fun `guardar informa error de conexion`() = runTest {
        cargarAna()
        coEvery { repository.actualizar(1, any()) } throws IOException()

        viewModel.guardar {}

        assertEquals(
            "No se pudieron guardar los cambios. Revisa la conexión.",
            viewModel.errorMessage
        )
    }

    @Test
    fun `guardar no duplica un guardado en curso`() = runTest {
        cargarAna()
        coEvery { repository.actualizar(1, any()) } coAnswers { delay(1_000); secondArg() }

        viewModel.guardar {}
        viewModel.guardar {}
        testScheduler.advanceUntilIdle()

        coVerify(exactly = 1) { repository.actualizar(1, any()) }
        assertNull(viewModel.errorMessage)
    }
}
