package com.example.capebe.ui.viewmodel

import android.content.Context
import com.example.capebe.data.local.entity.UsuarioEntity
import com.example.capebe.data.repository.UsuarioRepository
import com.example.capebe.model.RolUsuario
import com.example.capebe.util.MainDispatcherRule
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

// Pruebas de inicio de sesión y registro de cuentas.
class CuentasViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val context = mockk<Context>(relaxed = true)
    private val repository = mockk<UsuarioRepository>()

    private fun usuario(rol: String) = UsuarioEntity(
        id = 1, name = "Ana", email = "ana@capebe.cl", password = "1234", rol = rol
    )

    // ---------- LoginViewModel ----------

    private fun login(email: String = "ana@capebe.cl", password: String = "1234") =
        LoginViewModel(repository).apply {
            onEmailChanged(email)
            onPasswordChanged(password)
        }

    @Test
    fun `login exige correo y contrasena`() {
        val vm = login(password = "")

        vm.onLoginClick(context) { _, _ -> }

        assertEquals("Ingresa correo y contraseña.", vm.errorMessage)
    }

    @Test
    fun `login correcto entrega nombre y rol`() = runTest {
        coEvery { repository.autenticar("ana@capebe.cl", "1234") } returns
                usuario(RolUsuario.COLABORADOR.name)
        val vm = login()
        var resultado: Pair<String, String>? = null

        vm.onLoginClick(context) { nombre, rol -> resultado = nombre to rol }

        assertEquals("Ana" to "COLABORADOR", resultado)
        assertNull(vm.errorMessage)
    }

    @Test
    fun `login acepta el rol invitado`() = runTest {
        coEvery { repository.autenticar(any(), any()) } returns usuario(RolUsuario.INVITADO.name)
        val vm = login()
        var rol = ""

        vm.onLoginClick(context) { _, r -> rol = r }

        assertEquals("INVITADO", rol)
    }

    @Test
    fun `login rechaza un rol desconocido`() = runTest {
        coEvery { repository.autenticar(any(), any()) } returns usuario("ADMIN")
        val vm = login()

        vm.onLoginClick(context) { _, _ -> }

        assertEquals("El usuario tiene un rol no válido.", vm.errorMessage)
    }

    @Test
    fun `login con credenciales incorrectas muestra error`() = runTest {
        coEvery { repository.autenticar(any(), any()) } returns null
        val vm = login(password = "mala")

        vm.onLoginClick(context) { _, _ -> }

        assertEquals("Correo o contraseña incorrectos.", vm.errorMessage)
    }

    // ---------- RegisterViewModel ----------

    private fun registro(confirmacion: String = "1234") = RegisterViewModel(repository).apply {
        onNameChanged("Ana")
        onEmailChanged("ana@capebe.cl")
        onPasswordChanged("1234")
        onConfirmPasswordChanged(confirmacion)
    }

    @Test
    fun `registro exige todos los campos`() {
        val vm = RegisterViewModel(repository)

        vm.onRegisterClick(context) {}

        assertEquals("Por favor completa todos los campos.", vm.uiState.errorMessage)
    }

    @Test
    fun `registro exige contrasenas iguales`() {
        val vm = registro(confirmacion = "4321")

        vm.onRegisterClick(context) {}

        assertEquals("Las contraseñas no coinciden.", vm.uiState.errorMessage)
    }

    @Test
    fun `registro rechaza un correo ya usado`() = runTest {
        coEvery { repository.registrar(any()) } returns false
        val vm = registro()
        var exito = false

        vm.onRegisterClick(context) { exito = true }

        assertFalse(exito)
        assertEquals("El correo ya está registrado.", vm.uiState.errorMessage)
    }

    @Test
    fun `registro guarda la cuenta con el rol elegido`() = runTest {
        coEvery { repository.registrar(any()) } returns true
        val vm = registro()
        assertEquals(RolUsuario.INVITADO, vm.rol)
        vm.onRolChanged(RolUsuario.COLABORADOR)
        var exito = false

        vm.onRegisterClick(context) { exito = true }

        assertTrue(exito)
        assertNull(vm.uiState.errorMessage)
        coVerify {
            repository.registrar(match {
                it.email == "ana@capebe.cl" && it.rol == "COLABORADOR"
            })
        }
    }
}
