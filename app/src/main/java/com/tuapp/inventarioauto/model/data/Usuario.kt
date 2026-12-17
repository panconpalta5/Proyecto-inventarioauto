package com.tuapp.inventarioauto.model.data

data class Usuario(
    val id: Int? = null,
    val usuario: String,
    val contrasena: String,
    val rol: String
)