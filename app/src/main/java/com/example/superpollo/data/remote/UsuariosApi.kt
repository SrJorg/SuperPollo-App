package com.example.superpollo.data.remote

import com.example.superpollo.data.model.CambioRolRequest
import com.example.superpollo.data.model.PerfilRequest
import com.example.superpollo.data.model.Rol
import com.example.superpollo.data.model.UsuarioRemoto
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.Path

interface UsuariosApi {

    @GET("usuarios")
    suspend fun obtenerUsuarios(): List<UsuarioRemoto>

    @GET("usuarios/rol/{rol}")
    suspend fun obtenerPorRol(@Path("rol") rol: Rol): List<UsuarioRemoto>

    @PUT("usuarios/{id}")
    suspend fun actualizarPerfil(@Path("id") id: Int, @Body datos: PerfilRequest): UsuarioRemoto

    @PUT("usuarios/{id}/rol")
    suspend fun cambiarRol(@Path("id") id: Int, @Body datos: CambioRolRequest): UsuarioRemoto

    @DELETE("usuarios/{id}")
    suspend fun eliminar(@Path("id") id: Int)
}
