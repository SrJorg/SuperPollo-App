package com.example.superpollo.data.remote

import com.example.superpollo.data.model.LoginRequest
import com.example.superpollo.data.model.MensajeRespuesta
import com.example.superpollo.data.model.RecuperarRequest
import com.example.superpollo.data.model.RegistroRequest
import com.example.superpollo.data.model.RestablecerRequest
import com.example.superpollo.data.model.UsuarioRemoto
import retrofit2.http.Body
import retrofit2.http.POST

interface AuthApi {

    @POST("auth/login")
    suspend fun login(@Body datos: LoginRequest): UsuarioRemoto

    @POST("auth/registro")
    suspend fun registro(@Body datos: RegistroRequest): UsuarioRemoto

    @POST("auth/recuperar")
    suspend fun recuperar(@Body datos: RecuperarRequest): MensajeRespuesta

    @POST("auth/restablecer")
    suspend fun restablecer(@Body datos: RestablecerRequest): MensajeRespuesta
}
