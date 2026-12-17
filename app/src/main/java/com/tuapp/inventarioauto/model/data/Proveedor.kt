package com.tuapp.inventarioauto.model.data

data class Proveedor(
    val id: Int? = null,
    val codigo: String,
    val nombreComercial: String,
    val correo: String,
    val telefono: String,
    val categoriasSuministradas: String
)