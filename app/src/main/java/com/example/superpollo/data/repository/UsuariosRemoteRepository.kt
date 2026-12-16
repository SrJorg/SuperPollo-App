package com.example.superpollo.data.repository

import com.example.superpollo.data.model.CambioRolRequest
import com.example.superpollo.data.model.Rol
import com.example.superpollo.data.model.UsuarioRemoto
import com.example.superpollo.data.remote.ResultadoApi
import com.example.superpollo.data.remote.RetrofitClient
import com.example.superpollo.data.remote.UsuariosApi
import com.example.superpollo.data.remote.llamarApi

class UsuariosRemoteRepository(private val api: UsuariosApi = RetrofitClient.usuariosApi) {

    suspend fun obtenerPorRol(rol: Rol): ResultadoApi<List<UsuarioRemoto>> = llamarApi { api.obtenerPorRol(rol) }

    suspend fun listar(): ResultadoApi<List<UsuarioRemoto>> = llamarApi { api.obtenerUsuarios() }

    suspend fun cambiarRol(idUsuario: Int, rol: Rol): ResultadoApi<UsuarioRemoto> =
        llamarApi { api.cambiarRol(idUsuario, CambioRolRequest(rol)) }

    suspend fun eliminar(idUsuario: Int): ResultadoApi<Unit> = llamarApi { api.eliminar(idUsuario) }
}
