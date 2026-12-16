package com.example.superpollo.data.model

data class UmbralTemperatura(
    val edadDesde: Int,
    val edadHasta: Int,
    val temperaturaObjetivo: Double,
    val advertenciaMinima: Double,
    val criticaMinima: Double,
    val advertenciaMaxima: Double,
    val criticaMaxima: Double
){
    fun calcularEstado(temperatura: Double): EstadoGalpon {
        return when {
            temperatura <= criticaMinima || temperatura >= criticaMaxima -> EstadoGalpon.CRITICO
            temperatura <= advertenciaMinima || temperatura >= advertenciaMaxima -> EstadoGalpon.ADVERTENCIA
            else -> EstadoGalpon.NORMAL
        }
    }
}