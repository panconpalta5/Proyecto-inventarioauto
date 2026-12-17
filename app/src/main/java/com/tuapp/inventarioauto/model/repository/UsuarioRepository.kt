package com.tuapp.inventarioauto.model.repository

import com.tuapp.inventarioauto.model.data.Usuario
import com.tuapp.inventarioauto.model.network.UsuarioApi

class UsuarioRepository(private val api: UsuarioApi) {
    suspend fun login(usuario: String, contrasena: String): Usuario? {
        return try {
            val body = Usuario(usuario = usuario, contrasena = contrasena, rol = "")
            val response = api.login(body)
            if (response.isSuccessful) response.body() else null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun registrarUsuario(usuario: Usuario): Usuario? {
        return try {
            val usuarioParaCrear = usuario.copy(id = null)
            val response = api.createUsuario(usuarioParaCrear)
            if (response.isSuccessful) response.body() else null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}