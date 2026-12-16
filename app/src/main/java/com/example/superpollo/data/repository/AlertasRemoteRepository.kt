package com.example.superpollo.data.repository

import com.example.superpollo.data.model.AccionRemota
import com.example.superpollo.data.model.Alerta
import com.example.superpollo.data.model.ComentarioRequest
import com.example.superpollo.data.remote.AlertasApi
import com.example.superpollo.data.remote.ResultadoApi
import com.example.superpollo.data.remote.RetrofitClient
import com.example.superpollo.data.remote.llamarApi

class AlertasRemoteRepository(private val api: AlertasApi = RetrofitClient.alertasApi) {

    suspend fun obtener(): ResultadoApi<List<Alerta>> = llamarApi { api.obtenerAlertas() }

    /** Devuelve true si el servidor recibió la alerta; false si no hubo conexión. */
    suspend fun publicar(alerta: Alerta): Boolean =
        llamarApi { api.publicarAlerta(alerta) } is ResultadoApi.Exito

    suspend fun marcarAtendida(clave: String): Boolean =
        llamarApi { api.marcarAtendida(clave) } is ResultadoApi.Exito

    /** Devuelve el id que asignó el servidor, o null si no se pudo enviar. */
    suspend fun registrarAccion(accion: AccionRemota): Long? =
        (llamarApi { api.registrarAccion(accion) } as? ResultadoApi.Exito)?.datos?.id

    suspend fun editarAccion(idRemoto: Long, comentario: String): ResultadoApi<AccionRemota> =
        llamarApi { api.editarAccion(idRemoto, ComentarioRequest(comentario)) }

    suspend fun eliminarAccion(idRemoto: Long): ResultadoApi<Unit> =
        llamarApi { api.eliminarAccion(idRemoto) }
}
