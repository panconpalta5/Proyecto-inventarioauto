package com.tuapp.inventarioauto.model.network

import com.tuapp.inventarioauto.model.data.Proveedor
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ProveedorApi {
    @GET("api/proveedores")
    suspend fun getProveedores(): Response<List<Proveedor>>

    @GET("api/proveedores/{id}")
    suspend fun getProveedorById(@Path("id") id: Int): Response<Proveedor>

    @POST("api/proveedores")
    suspend fun createProveedor(@Body proveedor: Proveedor): Response<Proveedor>

    @PUT("api/proveedores/{id}")
    suspend fun updateProveedor(@Path("id") id: Int, @Body proveedor: Proveedor): Response<Proveedor>

    @DELETE("api/proveedores/{id}")
    suspend fun deleteProveedor(@Path("id") id: Int): Response<Unit>
}