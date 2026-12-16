package com.example.superpollo.domain

/** Traduce los datos de Open-Meteo a textos para el usuario. */
object ClimaReglas {

    /** Códigos WMO que usa Open-Meteo (weather_code). */
    fun descripcion(codigo: Int): String = when (codigo) {
        0 -> "Despejado"
        1, 2 -> "Parcialmente nublado"
        3 -> "Nublado"
        45, 48 -> "Neblina"
        in 51..57 -> "Llovizna"
        in 61..67, in 80..82 -> "Lluvia"
        in 71..77, 85, 86 -> "Nieve"
        in 95..99 -> "Tormenta"
        else -> "Sin datos"
    }

    /** Sugerencia para el galpón según el clima exterior; null si no hace falta. */
    fun consejo(temperatura: Double, humedad: Double): String? = when {
        temperatura >= 30 -> "Calor exterior: refuerza la ventilación de los galpones."
        temperatura <= 8 -> "Frío exterior: revisa la calefacción y cierra cortinas."
        humedad >= 85 -> "Humedad exterior alta: vigila la cama y la ventilación."
        else -> null
    }
}
