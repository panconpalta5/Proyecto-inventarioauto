package com.tuapp.inventarioauto.model.data

data class Producto(
    val id: Int? = null,
    val codigo: String,
    val nombre: String,
    val categoria: String,
    val marca: String,
    val cantidad: Int,
    val stockMinimo: Int,
    val ubicacion: String = "",
    val imagenUri: String = "",
    val descripcionBreve: String = "",
    val unidadMedida: String = "",
    val cantidadSugerida: Int = 0,
    val precioCompra: Double = 0.0,
    val precioVenta: Double = 0.0,
    val estado: String = "Activo",
    val fechaUltimoIngreso: String = "",
    val fechaUltimaSalida: String = "",
    val proveedorPrincipal: String = ""
)