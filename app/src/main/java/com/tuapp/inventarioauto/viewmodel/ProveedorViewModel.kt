package com.tuapp.inventarioauto.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuapp.inventarioauto.model.data.Proveedor
import com.tuapp.inventarioauto.model.repository.ProveedorRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ProveedorViewModel(private val repository: ProveedorRepository) : ViewModel() {
    private val _proveedores = MutableStateFlow<List<Proveedor>>(emptyList())
    val proveedores: StateFlow<List<Proveedor>> = _proveedores.asStateFlow()

    init {
        fetchProveedores()
    }

    fun fetchProveedores() {
        viewModelScope.launch {
            repository.getProveedores().collect { lista ->
                _proveedores.value = lista
            }
        }
    }

    fun guardarProveedor(codigo: String, nombre: String, correo: String, telefono: String, categorias: String) {
        viewModelScope.launch {
            repository.insertProveedor(
                Proveedor(
                    codigo = codigo,
                    nombreComercial = nombre,
                    correo = correo,
                    telefono = telefono,
                    categoriasSuministradas = categorias
                )
            )
            fetchProveedores()
        }
    }

    fun sincronizarProveedoresAPI() {
        viewModelScope.launch {
            fetchProveedores()
        }
    }
}