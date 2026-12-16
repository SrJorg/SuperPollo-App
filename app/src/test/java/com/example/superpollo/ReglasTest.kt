package com.example.superpollo

import com.example.superpollo.data.UmbralesData
import com.example.superpollo.data.model.EstadoGalpon
import com.example.superpollo.data.repository.GalponesSeed
import com.example.superpollo.domain.Reglas
import com.example.superpollo.data.model.Medicion
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ReglasTest {
    private val ahora = 1_700_000_000_000L
    private val mediciones = GalponesSeed.medicionesIniciales(ahora)

    @Test fun estadosIniciales() {
        val r = Reglas.armarResumenes(GalponesSeed.galpones, mediciones).associate { it.idGalpon to it.estado }
        assertEquals(EstadoGalpon.NORMAL, r[1])
        assertEquals(EstadoGalpon.CRITICO, r[2])
        assertEquals(EstadoGalpon.ADVERTENCIA, r[3])
    }

    @Test fun humedadFueraDeRangoEsAdvertencia() =
        assertEquals(EstadoGalpon.ADVERTENCIA, UmbralesData.evaluarHumedad(68.0))

    @Test fun alertaAtendidaSeMarca() {
        val res = Reglas.armarResumenes(GalponesSeed.galpones, mediciones)
        val sin = Reglas.generarAlertas(res, emptyMap())
        val primera = sin.first()
        val con = Reglas.generarAlertas(res, mapOf(primera.clave to ahora))
        assertTrue(con.first { it.clave == primera.clave }.atendida)
        assertTrue(sin.none { it.atendida })
    }

    @Test fun claveDeAlertaNoDependeDelIdLocal() {
        // Mismo id de Room (como pasaría en dos teléfonos distintos) pero distinto galpón/fecha.
        val a = Medicion(id = 49, idGalpon = 1, temperatura = 40.0, humedad = 60.0, fechaHora = ahora)
        val b = Medicion(id = 49, idGalpon = 2, temperatura = 40.0, humedad = 60.0, fechaHora = ahora + 1)
        assertNotEquals(Reglas.clavesDeMedicion(a), Reglas.clavesDeMedicion(b))
    }

    @Test fun clavesDeAlertasCoincidenConClavesDeMedicion() {
        val res = Reglas.armarResumenes(GalponesSeed.galpones, mediciones)
        val alerta = Reglas.generarAlertas(res, emptyMap()).first()
        val ultima = mediciones.filter { it.idGalpon == alerta.idGalpon }.maxBy { it.fechaHora }
        assertTrue(alerta.clave in Reglas.clavesDeMedicion(ultima))
        assertEquals(Reglas.claveAlerta(ultima.idGalpon, ultima.fechaHora, alerta.tipo), alerta.clave)
    }

    @Test fun indicadoresSumanTotal() {
        val res = Reglas.armarResumenes(GalponesSeed.galpones, mediciones)
        val i = Reglas.indicadores(GalponesSeed.galpones, res, mediciones)
        assertEquals(6, i.total)
        assertEquals(6, i.normales + i.advertencia + i.criticos + i.revision)
    }
}
