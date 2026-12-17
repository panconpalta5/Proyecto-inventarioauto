package com.tuapp.inventarioauto.model.repository

import com.tuapp.inventarioauto.model.data.Producto
import com.tuapp.inventarioauto.model.network.ProductoApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class ProductoRepository(private val api: ProductoApi) {
    fun getProductos(): Flow<List<Producto>> = flow {
        try {
            val response = api.getProductos()
            if (response.isSuccessful) {
                response.body()?.let { emit(it) } ?: emit(emptyList())
            } else {
                emit(emptyList())
            }
        } catch (e: Exception) {
            e.printStackTrace()
            emit(emptyList())
        }
    }

    suspend fun getProducto(id: Int): Producto? {
        return try {
            val response = api.getProductoById(id)
            if (response.isSuccessful) response.body() else null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun insertProducto(producto: Producto): Producto? {
        return try {
            val productoParaCrear = producto.copy(id = null)
            val response = api.createProducto(productoParaCrear)
            if (response.isSuccessful) response.body() else null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun updateProducto(producto: Producto): Producto? {
        return try {
            if (producto.id == null) return null
            val response = api.updateProducto(producto.id, producto)
            if (response.isSuccessful) response.body() else null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun eliminarProducto(producto: Producto) {
        try {
            if (producto.id != null) {
                api.deleteProducto(producto.id)
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}