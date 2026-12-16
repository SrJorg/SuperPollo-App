package com.example.superpollo.data.model

import com.google.gson.annotations.SerializedName

/** Respuesta de Open-Meteo (https://open-meteo.com), API pública y gratuita, sin clave. */
data class ClimaRespuesta(
    @SerializedName("current") val actual: ClimaActual?
)

data class ClimaActual(
    @SerializedName("time") val hora: String?,
    @SerializedName("temperature_2m") val temperatura: Double?,
    @SerializedName("relative_humidity_2m") val humedad: Double?,
    @SerializedName("wind_speed_10m") val viento: Double?,
    @SerializedName("weather_code") val codigo: Int?
)

/** Clima exterior ya listo para mostrar. */
data class Clima(
    val lugar: String,
    val temperatura: Double,
    val humedad: Double,
    val viento: Double,
    val codigo: Int,
    val descripcion: String,
    val consejo: String?
)

/** Ubicación de la granja (para consultar el clima exterior). */
data class Ubicacion(val nombre: String, val latitud: Double, val longitud: Double) {
    companion object {
        val GRANJA = Ubicacion("Santiago", -33.45, -70.66)
    }
}
