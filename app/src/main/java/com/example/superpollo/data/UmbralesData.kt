package com.example.superpollo.data

import com.example.superpollo.data.model.EstadoGalpon
import com.example.superpollo.data.model.UmbralTemperatura

object UmbralesData {
    const val HUMEDAD_MIN = 50.0
    const val HUMEDAD_MAX = 65.0
    const val HUMEDAD_CRITICA_MIN = 40.0
    const val HUMEDAD_CRITICA_MAX = 75.0

    val umbrales = listOf(
        UmbralTemperatura(
            edadDesde = 1, edadHasta = 3, temperaturaObjetivo = 32.0,
            advertenciaMinima = 30.0, criticaMinima = 28.0,
            advertenciaMaxima = 34.0, criticaMaxima = 36.0
        ),
        UmbralTemperatura(
            edadDesde = 4, edadHasta = 7, temperaturaObjetivo = 30.0,
            advertenciaMinima = 28.0, criticaMinima = 26.0,
            advertenciaMaxima = 32.0, criticaMaxima = 34.0
        ),
        UmbralTemperatura(
            edadDesde = 8, edadHasta = 14, temperaturaObjetivo = 28.0,
            advertenciaMinima = 26.0, criticaMinima = 24.0,
            advertenciaMaxima = 30.0, criticaMaxima = 32.0
        ),
        UmbralTemperatura(
            edadDesde = 15, edadHasta = 21, temperaturaObjetivo = 25.0,
            advertenciaMinima = 23.0, criticaMinima = 21.0,
            advertenciaMaxima = 27.0, criticaMaxima = 29.0
        ),
        UmbralTemperatura(
            edadDesde = 22, edadHasta = 27, temperaturaObjetivo = 22.0,
            advertenciaMinima = 20.0, criticaMinima = 18.0,
            advertenciaMaxima = 24.0, criticaMaxima = 26.0
        ),
        UmbralTemperatura(
            edadDesde = 28, edadHasta = 35, temperaturaObjetivo = 20.0,
            advertenciaMinima = 18.0, criticaMinima = 16.0,
            advertenciaMaxima = 22.0, criticaMaxima = 24.0
        ),
        UmbralTemperatura(
            edadDesde = 36, edadHasta = 42, temperaturaObjetivo = 20.0,
            advertenciaMinima = 18.0, criticaMinima = 16.0,
            advertenciaMaxima = 22.0, criticaMaxima = 24.0
        )
    )

    fun buscarPorEdad(edad: Int): UmbralTemperatura? =
        umbrales.find { edad in it.edadDesde..it.edadHasta }

    /** Estado según temperatura y edad de las aves. */
    fun evaluar(edad: Int, temperatura: Double): EstadoGalpon =
        buscarPorEdad(edad)?.calcularEstado(temperatura) ?: EstadoGalpon.REVISAR

    /** Estado según humedad relativa. */
    fun evaluarHumedad(humedad: Double): EstadoGalpon = when {
        humedad < HUMEDAD_CRITICA_MIN || humedad > HUMEDAD_CRITICA_MAX -> EstadoGalpon.CRITICO
        humedad < HUMEDAD_MIN || humedad > HUMEDAD_MAX -> EstadoGalpon.ADVERTENCIA
        else -> EstadoGalpon.NORMAL
    }

    private fun gravedad(e: EstadoGalpon): Int = when (e) {
        EstadoGalpon.NORMAL -> 0
        EstadoGalpon.REVISAR -> 1
        EstadoGalpon.ADVERTENCIA -> 2
        EstadoGalpon.CRITICO -> 3
    }

    /** Devuelve el estado más grave de los dos. */
    fun peor(a: EstadoGalpon, b: EstadoGalpon): EstadoGalpon =
        if (gravedad(a) >= gravedad(b)) a else b
}
