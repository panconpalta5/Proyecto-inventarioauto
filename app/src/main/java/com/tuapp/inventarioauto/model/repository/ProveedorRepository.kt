package com.tuapp.inventarioauto.model.repository

import com.tuapp.inventarioauto.model.data.Proveedor
import com.tuapp.inventarioauto.model.network.ProveedorApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class ProveedorRepository(private val api: ProveedorApi) {
    fun getProveedores(): Flow<List<Proveedor>> = flow {
        try {
            val response = api.getProveedores()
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

    suspend fun getProveedor(id: Int): Proveedor? {
        return try {
            val response = api.getProveedorById(id)
            if (response.isSuccessful) response.body() else null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun insertProveedor(proveedor: Proveedor): Proveedor? {
        return try {
            val proveedorParaCrear = proveedor.copy(id = null)
            val response = api.createProveedor(proveedorParaCrear)
            if (response.isSuccessful) response.body() else null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun updateProveedor(proveedor: Proveedor): Proveedor? {
        return try {
            if (proveedor.id == null) return null
            val response = api.updateProveedor(proveedor.id, proveedor)
            if (response.isSuccessful) response.body() else null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    suspend fun eliminarProveedor(id: Int) {
        try {
            api.deleteProveedor(id)
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}