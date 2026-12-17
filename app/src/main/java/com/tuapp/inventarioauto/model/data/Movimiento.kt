package com.tuapp.inventarioauto.model.data

data class Movimiento(
    val id: Int? = null,
    val productoId: Int,
    val tipo: String,
    val cantidad: Int,
    val fecha: String,
    val motivo: String
)