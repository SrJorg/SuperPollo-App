package com.example.superpollo.data.repository

import com.example.superpollo.data.local.GalponDao
import com.example.superpollo.data.model.Galpon
import com.example.superpollo.data.model.GalponRequest
import com.example.superpollo.data.remote.GalponesApi
import com.example.superpollo.data.remote.ResultadoApi
import com.example.superpollo.data.remote.RetrofitClient
import com.example.superpollo.data.remote.llamarApi
import kotlinx.coroutines.flow.Flow

/**
 * CRUD de galpones contra galpones-service. Room guarda una copia para que la app
 * funcione sin conexión; cada cambio exitoso en el servidor se refleja en Room.
 */
class GalponesRemoteRepository(
    private val galponDao: GalponDao,
    private val api: GalponesApi = RetrofitClient.galponesApi
) {

    val galpones: Flow<List<Galpon>> = galponDao.observarTodos()

    /** Descarga la lista del servidor y deja Room igual (incluye borrar los que el servidor eliminó). */
    suspend fun sincronizar(): ResultadoApi<List<Galpon>> =
        llamarApi { api.obtenerGalpones() }.also { r ->
            if (r is ResultadoApi.Exito) galponDao.reemplazarTodos(r.datos)
        }

    suspend fun crear(datos: GalponRequest): ResultadoApi<Galpon> =
        llamarApi { api.crear(datos) }.also { r ->
            if (r is ResultadoApi.Exito) galponDao.guardarTodos(listOf(r.datos))
        }

    suspend fun editar(id: Int, datos: GalponRequest): ResultadoApi<Galpon> =
        llamarApi { api.actualizar(id, datos) }.also { r ->
            if (r is ResultadoApi.Exito) galponDao.guardarTodos(listOf(r.datos))
        }

    suspend fun eliminar(id: Int): ResultadoApi<Unit> =
        llamarApi { api.eliminar(id) }.also { r ->
            if (r is ResultadoApi.Exito) galponDao.eliminar(id)
        }
}
