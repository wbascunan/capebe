package com.example.capebe.ui.viewmodel

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.capebe.data.database.AppDatabase
import com.example.capebe.data.repository.UsuarioRepository
import com.example.capebe.data.local.entity.UsuarioEntity
import com.example.capebe.model.RegisterModel
import kotlinx.coroutines.launch
import com.example.capebe.model.RolUsuario

// repositorio: se puede entregar uno de prueba; si no, usa Room.
class RegisterViewModel(
    private val repositorio: UsuarioRepository? = null
) : ViewModel() {

    var uiState by mutableStateOf(RegisterModel())
        private set
    // Rol seleccionado al crear la cuenta.
    // Por defecto, las cuentas nuevas son Invitado.
    var rol by mutableStateOf(RolUsuario.INVITADO)
        private set

    fun onRolChanged(nuevoRol: RolUsuario) {
        rol = nuevoRol
        uiState = uiState.copy(errorMessage = null)
    }

    fun onNameChanged(name: String) {
        uiState = uiState.copy(name = name, errorMessage = null)
    }

    fun onEmailChanged(email: String) {
        uiState = uiState.copy(email = email, errorMessage = null)
    }

    fun onPasswordChanged(password: String) {
        uiState = uiState.copy(password = password, errorMessage = null)
    }

    fun onConfirmPasswordChanged(confirmPassword: String) {
        uiState = uiState.copy(
            confirmPassword = confirmPassword,
            errorMessage = null
        )
    }

    fun onRegisterClick(
        context: Context,
        onSuccess: () -> Unit
    ) {
        val state = uiState

        if (
            state.name.isBlank() ||
            state.email.isBlank() ||
            state.password.isBlank()
        ) {
            uiState = uiState.copy(
                errorMessage = "Por favor completa todos los campos."
            )
            return
        }

        if (state.password != state.confirmPassword) {
            uiState = uiState.copy(
                errorMessage = "Las contraseñas no coinciden."
            )
            return
        }

        viewModelScope.launch {

            val repo = repositorio
                ?: UsuarioRepository(AppDatabase.getDatabase(context).usuarioDao())

            val registrado = repo.registrar(
                UsuarioEntity(
                    name = state.name,
                    email = state.email,
                    password = state.password,
                    rol = rol.name
                )
            )

            if (!registrado) {
                uiState = uiState.copy(
                    errorMessage = "El correo ya está registrado."
                )
            } else {
                uiState = uiState.copy(
                    errorMessage = null
                )
                onSuccess()
            }
        }
    }
}
