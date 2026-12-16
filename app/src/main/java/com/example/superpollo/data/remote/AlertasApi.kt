package com.example.superpollo.data.remote

import com.example.superpollo.data.model.AccionRemota
import com.example.superpollo.data.model.Alerta
import com.example.superpollo.data.model.ComentarioRequest
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface AlertasApi {

    @GET("alertas")
    suspend fun obtenerAlertas(): List<Alerta>

    @POST("alertas")
    suspend fun publicarAlerta(@Body alerta: Alerta): Alerta

    @PUT("alertas/{clave}/atendida")
    suspend fun marcarAtendida(@Path("clave") clave: String): Alerta

    @POST("acciones")
    suspend fun registrarAccion(@Body accion: AccionRemota): AccionRemota

    @PUT("acciones/{id}")
    suspend fun editarAccion(@Path("id") id: Long, @Body datos: ComentarioRequest): AccionRemota

    @DELETE("acciones/{id}")
    suspend fun eliminarAccion(@Path("id") id: Long)
}
