package com.example.superpollo.data.repository

import com.example.superpollo.data.local.LocalStore
import com.example.superpollo.data.model.LoginRequest
import com.example.superpollo.data.model.PerfilRequest
import com.example.superpollo.data.model.RecuperarRequest
import com.example.superpollo.data.model.RegistroRequest
import com.example.superpollo.data.model.RestablecerRequest
import com.example.superpollo.data.model.SesionUsuario
import com.example.superpollo.data.model.UsuarioRemoto
import com.example.superpollo.data.remote.AuthApi
import com.example.superpollo.data.remote.ResultadoApi
import com.example.superpollo.data.remote.UsuariosApi
import com.example.superpollo.data.remote.llamarApi
import kotlinx.coroutines.flow.Flow

/** Inicio de sesión, registro, recuperación de contraseña y perfil (usuarios-service + DataStore). */
class AuthRepository(
    private val authApi: AuthApi,
    private val usuariosApi: UsuariosApi,
    private val store: LocalStore
) {
    val sesion: Flow<SesionUsuario?> = store.sesion

    suspend fun login(correo: String, password: String): ResultadoApi<UsuarioRemoto> =
        llamarApi { authApi.login(LoginRequest(correo, password)) }.also { guardarSiExito(it) }

    suspend fun registrar(datos: RegistroRequest): ResultadoApi<UsuarioRemoto> =
        llamarApi { authApi.registro(datos) }.also { guardarSiExito(it) }

    suspend fun solicitarCodigo(correo: String): ResultadoApi<Unit> =
        llamarApi { authApi.recuperar(RecuperarRequest(correo)); Unit }

    suspend fun restablecer(correo: String, codigo: String, nuevaPassword: String): ResultadoApi<Unit> =
        llamarApi { authApi.restablecer(RestablecerRequest(correo, codigo, nuevaPassword)); Unit }

    suspend fun actualizarPerfil(idUsuario: Int, datos: PerfilRequest): ResultadoApi<UsuarioRemoto> =
        llamarApi { usuariosApi.actualizarPerfil(idUsuario, datos) }.also { guardarSiExito(it) }

    suspend fun cerrarSesion() = store.cerrarSesion()

    private suspend fun guardarSiExito(resultado: ResultadoApi<UsuarioRemoto>) {
        if (resultado is ResultadoApi.Exito) store.guardarSesion(resultado.datos)
    }
}
