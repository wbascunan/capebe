package com.example.capebe.data.repository

import com.example.capebe.data.api.AsignacionApi
import com.example.capebe.model.AsignacionApiModel
import com.example.capebe.util.Datos
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AsignacionRepositoryTest {

    private val api = mockk<AsignacionApi>()
    private val repository = AsignacionRepository(api)

    @Test
    fun `listar delega en la api`() = runTest {
        val lista = listOf(Datos.asignacion(1, 2, id = 5))
        coEvery { api.listar() } returns lista

        assertEquals(lista, repository.listar())
    }

    @Test
    fun `crear envia pasajero y vuelo`() = runTest {
        val esperado = AsignacionApiModel(pasajeroId = 1, vueloId = 2)
        coEvery { api.crear(esperado) } returns esperado.copy(id = 9)

        val resultado = repository.crear(1, 2)

        assertEquals(9L, resultado.id)
        coVerify { api.crear(esperado) }
    }

    @Test
    fun `eliminarPorPasajero acepta 204 y 404`() = runTest {
        coEvery { api.eliminarPorPasajero(1) } returns Datos.respuestaVacia(204)
        coEvery { api.eliminarPorPasajero(2) } returns Datos.respuestaVacia(404)

        assertTrue(repository.eliminarPorPasajero(1))
        assertTrue(repository.eliminarPorPasajero(2))
    }

    @Test
    fun `eliminarPorPasajero falla con error del servidor`() = runTest {
        coEvery { api.eliminarPorPasajero(1) } returns Datos.respuestaVacia(500)

        assertFalse(repository.eliminarPorPasajero(1))
    }
}
