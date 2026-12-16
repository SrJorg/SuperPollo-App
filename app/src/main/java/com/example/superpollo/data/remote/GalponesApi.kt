package com.example.superpollo.data.remote

import com.example.superpollo.data.model.Galpon
import com.example.superpollo.data.model.GalponRequest
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface GalponesApi {

    @GET("galpones")
    suspend fun obtenerGalpones(): List<Galpon>

    @POST("galpones")
    suspend fun crear(@Body datos: GalponRequest): Galpon

    @PUT("galpones/{id}")
    suspend fun actualizar(@Path("id") id: Int, @Body datos: GalponRequest): Galpon

    @DELETE("galpones/{id}")
    suspend fun eliminar(@Path("id") id: Int)
}
