package com.example.capebe.data.repository

import com.example.capebe.data.api.PasajeroApi
import com.example.capebe.util.Datos
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PasajeroRepositoryTest {

    private val api = mockk<PasajeroApi>()
    private val repository = PasajeroRepository(api)

    @Test
    fun `listar devuelve los pasajeros ordenados por id`() = runTest {
        coEvery { api.listar() } returns listOf(
            Datos.pasajero(id = 3), Datos.pasajero(id = 1), Datos.pasajero(id = 2)
        )

        val resultado = repository.listar()

        assertEquals(listOf(1L, 2L, 3L), resultado.map { it.id })
    }

    @Test
    fun `obtener crear y actualizar delegan en la api`() = runTest {
        val pasajero = Datos.pasajero()
        coEvery { api.obtener(1) } returns pasajero
        coEvery { api.crear(pasajero) } returns pasajero
        coEvery { api.actualizar(1, pasajero) } returns pasajero

        assertEquals(pasajero, repository.obtener(1))
        assertEquals(pasajero, repository.crear(pasajero))
        assertEquals(pasajero, repository.actualizar(1, pasajero))

        coVerify(exactly = 1) { api.obtener(1) }
        coVerify(exactly = 1) { api.crear(pasajero) }
        coVerify(exactly = 1) { api.actualizar(1, pasajero) }
    }

    @Test
    fun `eliminar es exitoso con 204`() = runTest {
        coEvery { api.eliminar(1) } returns Datos.respuestaVacia(204)
        assertTrue(repository.eliminar(1))
    }

    @Test
    fun `eliminar es exitoso si el pasajero ya no existia`() = runTest {
        coEvery { api.eliminar(1) } returns Datos.respuestaVacia(404)
        assertTrue(repository.eliminar(1))
    }

    @Test
    fun `eliminar falla con error del servidor`() = runTest {
        coEvery { api.eliminar(1) } returns Datos.respuestaVacia(500)
        assertFalse(repository.eliminar(1))
    }
}
