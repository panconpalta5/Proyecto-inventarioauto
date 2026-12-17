package com.tuapp.inventarioauto.model.repository

import com.tuapp.inventarioauto.model.data.Movimiento
import com.tuapp.inventarioauto.model.network.MovimientoApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

class MovimientoRepository(private val api: MovimientoApi) {
    fun getMovimientosPorProducto(productoId: Int): Flow<List<Movimiento>> = flow {
        try {
            val response = api.getMovimientosByProducto(productoId)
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

    suspend fun insertMovimiento(movimiento: Movimiento): Movimiento? {
        return try {
            val movimientoParaCrear = movimiento.copy(id = null)
            val response = api.createMovimiento(movimientoParaCrear)
            if (response.isSuccessful) response.body() else null
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }
}