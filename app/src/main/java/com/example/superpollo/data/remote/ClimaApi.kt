package com.example.superpollo.data.remote

import com.example.superpollo.data.model.ClimaRespuesta
import retrofit2.http.GET
import retrofit2.http.Query

/** API externa pública: Open-Meteo. */
interface ClimaApi {

    @GET("v1/forecast")
    suspend fun climaActual(
        @Query("latitude") latitud: Double,
        @Query("longitude") longitud: Double,
        @Query("current") variables: String = "temperature_2m,relative_humidity_2m,wind_speed_10m,weather_code",
        @Query("timezone") zonaHoraria: String = "auto"
    ): ClimaRespuesta
}
