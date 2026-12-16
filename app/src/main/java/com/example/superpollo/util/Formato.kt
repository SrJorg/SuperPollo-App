package com.example.superpollo.util

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val LOCALE_CL = Locale("es", "CL")

fun formatoFechaHora(ms: Long): String =
    SimpleDateFormat("d MMM yyyy · HH:mm", LOCALE_CL).format(Date(ms))

fun formatoHora(ms: Long): String =
    SimpleDateFormat("HH:mm", LOCALE_CL).format(Date(ms))

fun formatoDecimal(valor: Double): String =
    if (valor % 1.0 == 0.0) valor.toInt().toString() else String.format(LOCALE_CL, "%.1f", valor)

fun tiempoRelativo(ms: Long, ahora: Long = System.currentTimeMillis()): String {
    val minutos = ((ahora - ms) / 60_000).coerceAtLeast(0)
    return when {
        minutos < 1 -> "Hace instantes"
        minutos < 60 -> "Hace $minutos min"
        minutos < 24 * 60 -> "Hace ${minutos / 60} h"
        else -> "Hace ${minutos / (24 * 60)} d"
    }
}

fun duracionLegible(ms: Long): String {
    val totalMin = ms / 60_000
    val h = totalMin / 60
    val m = totalMin % 60
    return if (h > 0) "$h h $m min" else "$m min"
}
