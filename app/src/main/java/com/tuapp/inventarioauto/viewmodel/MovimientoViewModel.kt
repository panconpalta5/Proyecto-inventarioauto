package com.tuapp.inventarioauto.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.tuapp.inventarioauto.model.data.Movimiento
import com.tuapp.inventarioauto.model.data.Producto
import com.tuapp.inventarioauto.model.repository.MovimientoRepository
import com.tuapp.inventarioauto.model.repository.ProductoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

class MovimientoViewModel(
    private val movimientoRepository: MovimientoRepository,
    private val productoRepository: ProductoRepository
) : ViewModel() {

    private val _movimientos = MutableStateFlow<List<Movimiento>>(emptyList())
    val movimientos: StateFlow<List<Movimiento>> = _movimientos.asStateFlow()

    fun cargarMovimientosPorProducto(productoId: Int) {
        viewModelScope.launch {
            movimientoRepository.getMovimientosPorProducto(productoId).collect { lista ->
                _movimientos.value = lista
            }
        }
    }

    fun registrarMovimiento(producto: Producto, tipo: String, cantidadMov: Int, motivo: String) {
        viewModelScope.launch {
            val cantidadLimpia = abs(cantidadMov)
            val esIngreso = tipo.contains("Ingreso", ignoreCase = true) ||
                    (tipo.contains("Ajuste", ignoreCase = true) && cantidadMov > 0)

            val nuevaCantidad = if (esIngreso) {
                producto.cantidad + cantidadLimpia
            } else {
                val resta = producto.cantidad - cantidadLimpia
                if (resta < 0) {
                    return@launch
                }
                resta
            }

            val productoActualizado = producto.copy(cantidad = nuevaCantidad)
            productoRepository.updateProducto(productoActualizado)

            val fechaActual = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault()).format(Date())
            val movimiento = Movimiento(
                id = null,
                productoId = producto.id ?: 0,
                tipo = tipo.trim(),
                cantidad = cantidadLimpia,
                fecha = fechaActual,
                motivo = motivo
            )
            movimientoRepository.insertMovimiento(movimiento)
            
            producto.id?.let { cargarMovimientosPorProducto(it) }
        }
    }
}