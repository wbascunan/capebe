package com.example.capebe.data.repository

import com.example.capebe.data.local.dao.UsuarioDao
import com.example.capebe.data.local.entity.UsuarioEntity

// Cuentas de usuario guardadas en el dispositivo (Room).
class UsuarioRepository(
    private val dao: UsuarioDao
) {

    suspend fun buscarPorEmail(email: String): UsuarioEntity? =
        dao.getUserByEmail(email)

    // Devuelve el usuario si el correo y la contraseña coinciden.
    suspend fun autenticar(email: String, password: String): UsuarioEntity? {
        val usuario = buscarPorEmail(email) ?: return null
        return if (usuario.password == password) usuario else null
    }

    // false si el correo ya estaba registrado.
    suspend fun registrar(usuario: UsuarioEntity): Boolean {
        if (buscarPorEmail(usuario.email) != null) return false
        dao.registerUser(usuario)
        return true
    }
}
