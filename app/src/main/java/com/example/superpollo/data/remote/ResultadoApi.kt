package com.example.superpollo.data.remote

import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import java.io.IOException

/** Resultado de una llamada a un microservicio: éxito, error del servidor o sin conexión. */
sealed class ResultadoApi<out T> {

    data class Exito<T>(val datos: T) : ResultadoApi<T>()

    /** El servidor respondió con error (400, 401, 404, 409...). [errores] trae un mensaje por campo. */
    data class ErrorServidor(
        val codigo: Int,
        val mensaje: String,
        val errores: Map<String, String> = emptyMap()
    ) : ResultadoApi<Nothing>()

    /** No se pudo llegar al servidor (sin red, IP incorrecta o servicio apagado). */
    data object SinConexion : ResultadoApi<Nothing>()

    /** Mensaje general para mostrar al usuario. */
    open val mensajeUsuario: String?
        get() = when (this) {
            is Exito -> null
            is ErrorServidor -> mensaje
            SinConexion -> "No se pudo conectar con el servidor. Revisa tu conexión."
        }
}

/** Formato de error que devuelven los microservicios (GlobalExceptionHandler). */
private data class ErrorRespuesta(val status: Int?, val mensaje: String?, val errores: Map<String, String>?)

private val gson = Gson()

/** Ejecuta una llamada Retrofit y convierte cualquier resultado o excepción en [ResultadoApi]. */
suspend fun <T> llamarApi(bloque: suspend () -> T): ResultadoApi<T> =
    try {
        ResultadoApi.Exito(bloque())
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        val cuerpo = runCatching { e.response()?.errorBody()?.string() }.getOrNull()
        val error = cuerpo?.let { runCatching { gson.fromJson(it, ErrorRespuesta::class.java) }.getOrNull() }
        ResultadoApi.ErrorServidor(
            codigo = e.code(),
            mensaje = error?.mensaje ?: "Error del servidor (${e.code()})",
            errores = error?.errores.orEmpty()
        )
    } catch (e: IOException) {
        ResultadoApi.SinConexion
    } catch (e: Exception) {
        ResultadoApi.ErrorServidor(-1, "Respuesta inesperada del servidor")
    }
