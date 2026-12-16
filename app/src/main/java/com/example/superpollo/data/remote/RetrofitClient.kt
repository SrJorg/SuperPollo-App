package com.example.superpollo.data.remote

import com.example.superpollo.BuildConfig
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {

    // IP configurada en gradle.properties (superpollo.apiHost).
    private const val HOST = BuildConfig.API_HOST
    private const val URL_USUARIOS = "http://$HOST:8081/"
    private const val URL_GALPONES = "http://$HOST:8082/"
    private const val URL_ALERTAS = "http://$HOST:8083/"
    /** API externa pública (HTTPS). */
    private const val URL_CLIMA = "https://api.open-meteo.com/"

    private fun crearRetrofit(url: String): Retrofit =
        Retrofit.Builder()
            .baseUrl(url)
            .addConverterFactory(GsonConverterFactory.create())
            .build()

    val galponesApi: GalponesApi by lazy {
        crearRetrofit(URL_GALPONES).create(GalponesApi::class.java)
    }

    val alertasApi: AlertasApi by lazy {
        crearRetrofit(URL_ALERTAS).create(AlertasApi::class.java)
    }

    val authApi: AuthApi by lazy {
        crearRetrofit(URL_USUARIOS).create(AuthApi::class.java)
    }

    val usuariosApi: UsuariosApi by lazy {
        crearRetrofit(URL_USUARIOS).create(UsuariosApi::class.java)
    }

    val climaApi: ClimaApi by lazy {
        crearRetrofit(URL_CLIMA).create(ClimaApi::class.java)
    }
}
