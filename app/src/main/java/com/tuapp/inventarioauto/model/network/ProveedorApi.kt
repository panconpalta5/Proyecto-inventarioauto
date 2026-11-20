package com.tuapp.inventarioauto.model.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

data class ProveedorDto(
    val id: Int,
    val name: String,
    val email: String,
    val phone: String
)

interface ProveedorApi {
    @GET("users")
    suspend fun getProveedores(): List<ProveedorDto>
}

object RetrofitInstance {
    private const val BASE_URL = "https://jsonplaceholder.typicode.com/"

    val api: ProveedorApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ProveedorApi::class.java)
    }
}
