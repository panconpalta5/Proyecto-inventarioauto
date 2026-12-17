package com.tuapp.inventarioauto.model.network

import com.tuapp.inventarioauto.model.data.Movimiento
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Path

interface MovimientoApi {
    @GET("api/movimientos")
    suspend fun getMovimientos(): Response<List<Movimiento>>

    @GET("api/movimientos/producto/{id}")
    suspend fun getMovimientosByProducto(@Path("id") id: Int): Response<List<Movimiento>>

    @POST("api/movimientos")
    suspend fun createMovimiento(@Body movimiento: Movimiento): Response<Movimiento>
}