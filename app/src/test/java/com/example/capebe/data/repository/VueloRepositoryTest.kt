package com.example.capebe.data.repository

import com.example.capebe.data.api.VueloApi
import com.example.capebe.util.Datos
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class VueloRepositoryTest {

    private val api = mockk<VueloApi>()
    private val repository = VueloRepository(api)

    @Test
    fun `listar devuelve los vuelos ordenados por id`() = runTest {
        coEvery { api.listar() } returns listOf(Datos.vuelo(id = 2), Datos.vuelo(id = 1))

        assertEquals(listOf(1L, 2L), repository.listar().map { it.id })
    }

    @Test
    fun `obtener y crear delegan en la api`() = runTest {
        val vuelo = Datos.vuelo()
        coEvery { api.obtener(1) } returns vuelo
        coEvery { api.crear(vuelo) } returns vuelo

        assertEquals(vuelo, repository.obtener(1))
        assertEquals(vuelo, repository.crear(vuelo))
    }
}
