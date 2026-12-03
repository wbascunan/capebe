package com.example.capebe.data.repository

import com.example.capebe.data.local.dao.UsuarioDao
import com.example.capebe.data.local.entity.UsuarioEntity
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class UsuarioRepositoryTest {

    private val dao = mockk<UsuarioDao>()
    private val repository = UsuarioRepository(dao)

    private val usuario = UsuarioEntity(
        id = 1, name = "Ana", email = "ana@capebe.cl", password = "1234", rol = "COLABORADOR"
    )

    @Test
    fun `autenticar devuelve el usuario con credenciales correctas`() = runTest {
        coEvery { dao.getUserByEmail("ana@capebe.cl") } returns usuario

        assertEquals(usuario, repository.autenticar("ana@capebe.cl", "1234"))
    }

    @Test
    fun `autenticar devuelve null con contrasena incorrecta`() = runTest {
        coEvery { dao.getUserByEmail("ana@capebe.cl") } returns usuario

        assertNull(repository.autenticar("ana@capebe.cl", "otra"))
    }

    @Test
    fun `autenticar devuelve null si el correo no existe`() = runTest {
        coEvery { dao.getUserByEmail(any()) } returns null

        assertNull(repository.autenticar("nadie@capebe.cl", "1234"))
    }

    @Test
    fun `registrar guarda un correo nuevo`() = runTest {
        coEvery { dao.getUserByEmail(any()) } returns null
        coEvery { dao.registerUser(usuario) } just runs

        assertTrue(repository.registrar(usuario))
        coVerify(exactly = 1) { dao.registerUser(usuario) }
    }

    @Test
    fun `registrar rechaza un correo existente`() = runTest {
        coEvery { dao.getUserByEmail("ana@capebe.cl") } returns usuario

        assertFalse(repository.registrar(usuario))
        coVerify(exactly = 0) { dao.registerUser(any()) }
    }
}
