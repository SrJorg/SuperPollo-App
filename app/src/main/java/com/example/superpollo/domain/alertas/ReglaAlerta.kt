package com.example.superpollo.domain.alertas

import com.example.superpollo.data.UmbralesData
import com.example.superpollo.data.model.Alerta
import com.example.superpollo.data.model.EstadoGalpon
import com.example.superpollo.data.model.TipoAlerta
import com.example.superpollo.domain.Reglas
import com.example.superpollo.ui.model.GalponResumen
import com.example.superpollo.util.formatoDecimal

/**
 * Regla que decide si la última medición de un galpón genera una alerta.
 * [evaluar] es común a todas las reglas; cada subclase define qué estado revisa, el título y el detalle.
 */
abstract class ReglaAlerta(val tipo: TipoAlerta) {

    /** Estado de la variable que revisa esta regla. */
    protected abstract fun estado(resumen: GalponResumen): EstadoGalpon

    protected abstract fun titulo(resumen: GalponResumen): String

    protected abstract fun detalle(resumen: GalponResumen): String

    /** Solo advertencia y crítico generan alerta. */
    protected open fun generaAlerta(estado: EstadoGalpon): Boolean =
        estado == EstadoGalpon.ADVERTENCIA || estado == EstadoGalpon.CRITICO

    /** Devuelve la alerta o null si la medición está dentro de rango. */
    fun evaluar(resumen: GalponResumen): Alerta? {
        val estado = estado(resumen)
        if (!generaAlerta(estado)) return null
        return Alerta(
            clave = Reglas.claveAlerta(resumen.idGalpon, resumen.fechaHora, tipo),
            idGalpon = resumen.idGalpon,
            nombreGalpon = resumen.nombre,
            sector = resumen.sector,
            tipo = tipo,
            titulo = titulo(resumen),
            detalle = detalle(resumen),
            severidad = estado,
            fechaHora = resumen.fechaHora,
            atendidaEn = null
        )
    }
}

/** Temperatura fuera del rango que corresponde a la edad de las aves. */
class ReglaTemperatura : ReglaAlerta(TipoAlerta.TEMPERATURA) {
    override fun estado(resumen: GalponResumen) = resumen.estadoTemperatura
    override fun titulo(resumen: GalponResumen) = "Temperatura fuera de rango"
    override fun detalle(resumen: GalponResumen) = "${formatoDecimal(resumen.temperatura)} °C"
}

/** Humedad relativa fuera del rango recomendado (50 a 65 %). */
class ReglaHumedad : ReglaAlerta(TipoAlerta.HUMEDAD) {
    override fun estado(resumen: GalponResumen) = resumen.estadoHumedad
    override fun titulo(resumen: GalponResumen) =
        if (resumen.humedad > UmbralesData.HUMEDAD_MAX) "Humedad elevada" else "Humedad baja"
    override fun detalle(resumen: GalponResumen) = "${formatoDecimal(resumen.humedad)} %"
}
