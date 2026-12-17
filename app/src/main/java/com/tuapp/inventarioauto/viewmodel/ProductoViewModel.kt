package com.tuapp.inventarioauto.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuapp.inventarioauto.model.ProductoUiState
import com.tuapp.inventarioauto.model.data.Producto
import com.tuapp.inventarioauto.model.repository.ProductoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class ProductoViewModel(private val repository: ProductoRepository) : ViewModel() {
    private val _uiState = MutableStateFlow(ProductoUiState())
    val uiState: StateFlow<ProductoUiState> = _uiState.asStateFlow()

    private val _productoSeleccionado = MutableStateFlow<Producto?>(null)
    val productoSeleccionado: StateFlow<Producto?> = _productoSeleccionado.asStateFlow()

    private val _productos = MutableStateFlow<List<Producto>>(emptyList())
    val productos: StateFlow<List<Producto>> = _productos.asStateFlow()

    init {
        fetchProductos()
    }

    private fun fetchProductos() {
        viewModelScope.launch {
            repository.getProductos().collect { lista ->
                _productos.value = lista
            }
        }
    }

    val productosBajoStock = _productos.map { prodList -> 
        prodList.filter { it.cantidad <= it.stockMinimo } 
    }

    fun actualizarEstado(nuevoEstado: ProductoUiState) {
        _uiState.value = nuevoEstado
    }

    fun resetEstadoGuardado() {
        _uiState.value = _uiState.value.copy(guardadoExitosamente = false)
    }

    fun guardarProducto() {
        val estado = _uiState.value
        val cantidadInt = estado.cantidad.toIntOrNull()
        val stockMinimoInt = estado.stockMinimo.toIntOrNull()

        val codigoErr = if (estado.codigo.isBlank()) "Campo obligatorio" else null
        val nombreErr = if (estado.nombre.isBlank()) "Campo obligatorio" else null
        val categoriaErr = if (estado.categoria.isBlank()) "Campo obligatorio" else null
        val cantidadErr = if (cantidadInt == null || cantidadInt < 0) "Debe ser un número >= 0" else null
        val stockErr = if (stockMinimoInt == null || stockMinimoInt < 0) "Debe ser un número >= 0" else null

        if (codigoErr != null || nombreErr != null || categoriaErr != null || cantidadErr != null || stockErr != null) {
            _uiState.value = estado.copy(
                codigoError = codigoErr,
                nombreError = nombreErr,
                categoriaError = categoriaErr,
                cantidadError = cantidadErr,
                stockMinimoError = stockErr
            )
            return
        }

        _uiState.value = estado.copy(guardando = true)

        viewModelScope.launch {
            val producto = Producto(
                id = estado.id.takeIf { it != 0 },
                codigo = estado.codigo,
                nombre = estado.nombre,
                categoria = estado.categoria,
                marca = estado.marca,
                cantidad = cantidadInt ?: 0,
                stockMinimo = stockMinimoInt ?: 0,
                ubicacion = estado.zona,
                imagenUri = estado.imagenUri,
                descripcionBreve = "",
                unidadMedida = "Unidad",
                cantidadSugerida = stockMinimoInt ?: 0,
                precioCompra = 0.0,
                precioVenta = 0.0,
                estado = "Activo",
                fechaUltimoIngreso = "",
                fechaUltimaSalida = "",
                proveedorPrincipal = ""
            )

            if (producto.id == null) {
                repository.insertProducto(producto)
            } else {
                repository.updateProducto(producto)
            }

            _uiState.value = ProductoUiState(guardadoExitosamente = true)
            fetchProductos()
        }
    }

    fun seleccionarProducto(producto: Producto) {
        _productoSeleccionado.value = producto
        _uiState.value = ProductoUiState(
            id = producto.id ?: 0,
            codigo = producto.codigo,
            nombre = producto.nombre,
            categoria = producto.categoria,
            marca = producto.marca,
            cantidad = producto.cantidad.toString(),
            stockMinimo = producto.stockMinimo.toString(),
            zona = producto.ubicacion,
            estante = "",
            repisa = "",
            imagenUri = producto.imagenUri
        )
    }

    fun prepararNuevoProducto() {
        _productoSeleccionado.value = null
        _uiState.value = ProductoUiState()
    }

    fun eliminarProductoSeleccionado(onSuccess: () -> Unit) {
        val producto = _productoSeleccionado.value
        if (producto != null) {
            viewModelScope.launch {
                repository.eliminarProducto(producto)
                fetchProductos()
                onSuccess()
            }
        }
    }
}