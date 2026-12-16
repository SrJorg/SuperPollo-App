package com.example.superpollo.data.repository

import com.example.superpollo.data.model.Clima
import com.example.superpollo.data.model.Ubicacion
import com.example.superpollo.data.remote.ClimaApi
import com.example.superpollo.data.remote.ResultadoApi
import com.example.superpollo.data.remote.RetrofitClient
import com.example.superpollo.data.remote.llamarApi
import com.example.superpollo.domain.ClimaReglas

/** Clima exterior desde la API pública Open-Meteo. */
class ClimaRepository(private val api: ClimaApi = RetrofitClient.climaApi) {

    suspend fun obtener(ubicacion: Ubicacion = Ubicacion.GRANJA): ResultadoApi<Clima> =
        when (val r = llamarApi { api.climaActual(ubicacion.latitud, ubicacion.longitud) }) {
            is ResultadoApi.Exito -> {
                val a = r.datos.actual
                val temperatura = a?.temperatura
                val humedad = a?.humedad
                if (a == null || temperatura == null || humedad == null) {
                    ResultadoApi.ErrorServidor(-1, "El servicio del clima no envió datos")
                } else {
                    val codigo = a.codigo ?: -1
                    ResultadoApi.Exito(
                        Clima(
                            lugar = ubicacion.nombre,
                            temperatura = temperatura,
                            humedad = humedad,
                            viento = a.viento ?: 0.0,
                            codigo = codigo,
                            descripcion = ClimaReglas.descripcion(codigo),
                            consejo = ClimaReglas.consejo(temperatura, humedad)
                        )
                    )
                }
            }
            is ResultadoApi.ErrorServidor -> r
            ResultadoApi.SinConexion -> ResultadoApi.SinConexion
        }
}
