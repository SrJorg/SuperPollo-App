package com.example.superpollo.data.repository

import com.example.superpollo.data.model.Galpon
import com.example.superpollo.data.model.Medicion

/** Datos de partida (simulan lo que enviarían los sensores de cada galpón). */
object GalponesSeed {

    val galpones = listOf(
        Galpon(idGalpon = 1, nomGalpon = "Galpón 1", idSector = "1A", edadAve = 1),
        Galpon(idGalpon = 2, nomGalpon = "Galpón 2", idSector = "1B", edadAve = 5),
        Galpon(idGalpon = 3, nomGalpon = "Galpón 3", idSector = "2A", edadAve = 12),
        Galpon(idGalpon = 4, nomGalpon = "Galpón 4", idSector = "2B", edadAve = 20),
        Galpon(idGalpon = 5, nomGalpon = "Galpón 5", idSector = "3A", edadAve = 30),
        Galpon(idGalpon = 6, nomGalpon = "Galpón 6", idSector = "3B", edadAve = 40)
    )

    // Último valor medido por galpón: temperatura, humedad y hace cuántos minutos.
    private data class Base(val temp: Double, val hum: Double, val haceMin: Long)

    private val bases = mapOf(
        1 to Base(32.0, 60.0, 5),
        2 to Base(35.0, 65.0, 12),
        3 to Base(31.0, 68.0, 28),
        4 to Base(20.0, 45.0, 60),
        5 to Base(25.0, 70.0, 62),
        6 to Base(21.0, 60.0, 8)
    )

    // Pequeñas variaciones deterministas para dibujar un historial de 24 h (cada 3 h).
    private val variacionTemp = listOf(-1.2, 0.5, 1.0, -0.6, 0.8, -0.4, 0.3)
    private val variacionHum = listOf(2.0, -1.5, 1.0, -2.0, 1.5, -1.0, 0.5)

    fun medicionesIniciales(ahora: Long): List<Medicion> {
        var id = 1
        val lista = mutableListOf<Medicion>()
        galpones.forEach { g ->
            val b = bases.getValue(g.idGalpon)
            val ultima = ahora - b.haceMin * 60_000
            variacionTemp.forEachIndexed { i, vt ->
                val horasAtras = (variacionTemp.size - i) * 3L
                lista += Medicion(
                    id = id++,
                    idGalpon = g.idGalpon,
                    temperatura = (b.temp + vt),
                    humedad = (b.hum + variacionHum[i]).coerceIn(0.0, 100.0),
                    fechaHora = ultima - horasAtras * 3_600_000
                )
            }
            lista += Medicion(id++, g.idGalpon, b.temp, b.hum, ultima)
        }
        return lista
    }
}
