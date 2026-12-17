package com.tuapp.inventarioauto.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuapp.inventarioauto.model.data.Usuario
import com.tuapp.inventarioauto.model.repository.UsuarioRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class UsuarioViewModel(private val repository: UsuarioRepository) : ViewModel() {
    private val _usuarioActual = MutableStateFlow<Usuario?>(null)
    val usuarioActual: StateFlow<Usuario?> = _usuarioActual.asStateFlow()

    fun login(usuario: String, contrasena: String, onSuccess: () -> Unit, onError: () -> Unit) {
        viewModelScope.launch {
            val user = repository.login(usuario, contrasena)
            if (user != null) {
                _usuarioActual.value = user
                onSuccess()
            } else {
                onError()
            }
        }
    }

    fun registrarOperador(usuario: String, contrasena: String) {
        viewModelScope.launch {
            repository.registrarUsuario(Usuario(usuario = usuario, contrasena = contrasena, rol = "operador"))
        }
    }
}