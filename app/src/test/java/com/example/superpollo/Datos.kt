package com.example.superpollo

import com.example.superpollo.data.model.Galpon
import com.example.superpollo.data.model.Rol
import com.example.superpollo.data.model.UsuarioRemoto
import com.example.superpollo.data.remote.ResultadoApi
import okhttp3.ResponseBody.Companion.toResponseBody
import retrofit2.HttpException
import retrofit2.Response

/** Datos de prueba compartidos por los tests. */
object Datos {
    val admin = UsuarioRemoto(7, "Valentina Díaz", "admin@agropollo.cl", "+56912345677", "Mañana", Rol.ADMINISTRADOR)
    val operario = UsuarioRemoto(1, "Carlos Muñoz", "carlos.munoz@agropollo.cl", "+56912345671", "Mañana", Rol.OPERARIO)
    val galpon = Galpon(1, "Galpón 1", "1A", 10)

    val sinConexion = ResultadoApi.SinConexion

    fun errorCampos(vararg campos: Pair<String, String>) =
        ResultadoApi.ErrorServidor(400, "Hay campos con errores", campos.toMap())

    /** Excepción igual a la que lanza Retrofit cuando el servidor responde con error. */
    fun httpError(codigo: Int, json: String) =
        HttpException(Response.error<Any>(codigo, json.toResponseBody()))
}
