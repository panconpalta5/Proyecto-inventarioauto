package com.tuapp.inventarioauto.model.network

import com.tuapp.inventarioauto.model.data.Producto
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ProductoApi {
    @GET("api/productos")
    suspend fun getProductos(): Response<List<Producto>>

    @GET("api/productos/{id}")
    suspend fun getProductoById(@Path("id") id: Int): Response<Producto>

    @POST("api/productos")
    suspend fun createProducto(@Body producto: Producto): Response<Producto>

    @PUT("api/productos/{id}")
    suspend fun updateProducto(@Path("id") id: Int, @Body producto: Producto): Response<Producto>

    @DELETE("api/productos/{id}")
    suspend fun deleteProducto(@Path("id") id: Int): Response<Unit>
}