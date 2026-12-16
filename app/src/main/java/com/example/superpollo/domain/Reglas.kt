package com.example.superpollo.domain

import com.example.superpollo.data.UmbralesData
import com.example.superpollo.data.model.Accion
import com.example.superpollo.data.model.Alerta
import com.example.superpollo.data.model.EstadoGalpon
import com.example.superpollo.data.model.Evento
import com.example.superpollo.data.model.Galpon
import com.example.superpollo.data.model.Medicion
import com.example.superpollo.data.model.TipoAlerta
import com.example.superpollo.data.model.TipoEvento
import com.example.superpollo.domain.alertas.ReglaAlerta
import com.example.superpollo.domain.alertas.ReglaHumedad
import com.example.superpollo.domain.alertas.ReglaTemperatura
import com.example.superpollo.ui.model.GalponResumen

data class Indicadores(
    val total: Int,
    val normales: Int,
    val advertencia: Int,
    val criticos: Int,
    val revision: Int,
    val cumplimiento: Int
)

data class PuntoSerie(val tiempo: Long, val valor: Double)

enum class Metrica { TEMPERATURA, HUMEDAD }
object Reglas {

    /** Clave única de una alerta: galpón + fecha de la medición + tipo (igual en todos los teléfonos). */
    fun claveAlerta(idGalpon: Int, fechaHora: Long, tipo: TipoAlerta): String =
        "$idGalpon-$fechaHora-${tipo.name}"

    /** Claves posibles de las alertas asociadas a una medición. */
    fun clavesDeMedicion(medicion: Medicion): List<String> =
        TipoAlerta.entries.map { claveAlerta(medicion.idGalpon, medicion.fechaHora, it) }

    fun armarResumenes(galpones: List<Galpon>, mediciones: List<Medicion>): List<GalponResumen> =
        galpones.mapNotNull { g ->
            val ultima = mediciones
                .filter { it.idGalpon == g.idGalpon }
                .maxByOrNull { it.fechaHora } ?: return@mapNotNull null
            val estadoTemp = UmbralesData.evaluar(g.edadAve, ultima.temperatura)
            val estadoHum = UmbralesData.evaluarHumedad(ultima.humedad)
            GalponResumen(
                idGalpon = g.idGalpon,
                nombre = g.nomGalpon,
                sector = g.idSector,
                edadAve = g.edadAve,
                idMedicion = ultima.id,
                temperatura = ultima.temperatura,
                humedad = ultima.humedad,
                fechaHora = ultima.fechaHora,
                estadoTemperatura = estadoTemp,
                estadoHumedad = estadoHum,
                estado = UmbralesData.peor(estadoTemp, estadoHum)
            )
        }

    private fun fueraDeRango(e: EstadoGalpon) =
        e == EstadoGalpon.ADVERTENCIA || e == EstadoGalpon.CRITICO

    /** Reglas de alerta que se aplican a cada galpón. */
    val reglasAlerta: List<ReglaAlerta> = listOf(ReglaTemperatura(), ReglaHumedad())

    fun generarAlertas(resumenes: List<GalponResumen>, atendidas: Map<String, Long>): List<Alerta> =
        resumenes.flatMap { r ->
            reglasAlerta.mapNotNull { regla -> regla.evaluar(r) }
        }.map { it.copy(atendidaEn = atendidas[it.clave]) }
            .sortedWith(
                compareBy<Alerta> { if (it.severidad == EstadoGalpon.CRITICO) 0 else 1 }
                    .thenByDescending { it.fechaHora }
            )

    fun construirEventos(galpones: List<Galpon>, acciones: List<Accion>, alertas: List<Alerta>): List<Evento> {
        val nombres = galpones.associate { it.idGalpon to it.nomGalpon }
        val deAcciones = acciones.map {
            Evento(
                id = "a${it.id}", tipo = TipoEvento.ACCION, idGalpon = it.idGalpon,
                titulo = "Acción registrada",
                detalle = "${nombres[it.idGalpon] ?: "Galpón"} · ${it.tipo.titulo}",
                fechaHora = it.fechaHora, etiqueta = "Registrada", severidad = null
            )
        }
        val deAlertas = alertas.map {
            Evento(
                id = "l${it.clave}", tipo = TipoEvento.ALERTA, idGalpon = it.idGalpon,
                titulo = if (it.atendida) "Alerta resuelta" else "Alerta activa",
                detalle = "${it.nombreGalpon} · ${it.titulo}",
                fechaHora = it.atendidaEn ?: it.fechaHora,
                etiqueta = if (it.atendida) "Atendida" else "Pendiente",
                severidad = it.severidad
            )
        }
        return (deAcciones + deAlertas).sortedByDescending { it.fechaHora }
    }

    fun indicadores(galpones: List<Galpon>, resumenes: List<GalponResumen>, mediciones: List<Medicion>): Indicadores {
        val edades = galpones.associate { it.idGalpon to it.edadAve }
        val enRango = mediciones.count {
            val edad = edades[it.idGalpon] ?: return@count false
            UmbralesData.peor(
                UmbralesData.evaluar(edad, it.temperatura),
                UmbralesData.evaluarHumedad(it.humedad)
            ) == EstadoGalpon.NORMAL
        }
        val cumplimiento = if (mediciones.isEmpty()) 0 else (enRango * 100) / mediciones.size
        return Indicadores(
            total = resumenes.size,
            normales = resumenes.count { it.estado == EstadoGalpon.NORMAL },
            advertencia = resumenes.count { it.estado == EstadoGalpon.ADVERTENCIA },
            criticos = resumenes.count { it.estado == EstadoGalpon.CRITICO },
            revision = resumenes.count { it.estado == EstadoGalpon.REVISAR },
            cumplimiento = cumplimiento
        )
    }

    fun serie(idGalpon: Int, mediciones: List<Medicion>, metrica: Metrica): List<PuntoSerie> =
        mediciones.filter { it.idGalpon == idGalpon }
            .sortedBy { it.fechaHora }
            .map { PuntoSerie(it.fechaHora, if (metrica == Metrica.TEMPERATURA) it.temperatura else it.humedad) }

    /** Cantidad de mediciones fuera de rango por tipo, sobre todo el historial. */
    fun incidenciasPorTipo(galpones: List<Galpon>, mediciones: List<Medicion>): Map<TipoAlerta, Int> {
        val edades = galpones.associate { it.idGalpon to it.edadAve }
        var temp = 0
        var hum = 0
        mediciones.forEach {
            val edad = edades[it.idGalpon] ?: return@forEach
            if (fueraDeRango(UmbralesData.evaluar(edad, it.temperatura))) temp++
            if (fueraDeRango(UmbralesData.evaluarHumedad(it.humedad))) hum++
        }
        return mapOf(TipoAlerta.TEMPERATURA to temp, TipoAlerta.HUMEDAD to hum)
    }

    fun incidenciasPorGalpon(galpones: List<Galpon>, mediciones: List<Medicion>): List<Pair<Galpon, Int>> =
        galpones.map { g ->
            val n = mediciones.filter { it.idGalpon == g.idGalpon }.count {
                fueraDeRango(UmbralesData.evaluar(g.edadAve, it.temperatura)) ||
                    fueraDeRango(UmbralesData.evaluarHumedad(it.humedad))
            }
            g to n
        }.sortedByDescending { it.second }

    /** Tiempo medio entre que ocurrió una alerta y alguien la atendió. */
    fun tiempoMedioResolucion(alertas: List<Alerta>): Long? {
        val tiempos = alertas.mapNotNull { a -> a.atendidaEn?.let { (it - a.fechaHora).coerceAtLeast(0) } }
        return if (tiempos.isEmpty()) null else tiempos.average().toLong()
    }
}
