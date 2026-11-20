package com.tuapp.inventarioauto.model.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "productos")
data class ProductoEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val codigo: String,
    val nombre: String,
    val categoria: String,
    val marca: String,
    val cantidad: Int,
    val stockMinimo: Int,
    val zona: String = "",
    val estante: String = "",
    val repisa: String = "",
    val imagenUri: String = ""
)