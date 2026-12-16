package com.example.superpollo.repository

import com.example.superpollo.Datos
import com.example.superpollo.data.model.ClimaActual
import com.example.superpollo.data.model.ClimaRespuesta
import com.example.superpollo.data.model.Ubicacion
import com.example.superpollo.data.remote.ClimaApi
import com.example.superpollo.data.remote.ResultadoApi
import com.example.superpollo.data.repository.ClimaRepository
import com.example.superpollo.domain.ClimaReglas
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import java.io.IOException

class ClimaRepositoryTest {

    private val api = mockk<ClimaApi>()
    private val repo = ClimaRepository(api)
    private val granja = Ubicacion.GRANJA

    @Test fun convierteLaRespuestaDeOpenMeteo() = runTest {
        coEvery { api.climaActual(granja.latitud, granja.longitud, any(), any()) } returns
            ClimaRespuesta(ClimaActual("2026-12-16T12:00", 32.4, 40.0, 12.0, 0))
        val clima = (repo.obtener() as ResultadoApi.Exito).datos
        assertEquals("Santiago", clima.lugar)
        assertEquals("Despejado", clima.descripcion)
        assertEquals(32.4, clima.temperatura, 0.0)
        assertEquals("Calor exterior: refuerza la ventilación de los galpones.", clima.consejo)
    }

    @Test fun respuestaVaciaEsError() = runTest {
        coEvery { api.climaActual(any(), any(), any(), any()) } returns ClimaRespuesta(null)
        assertEquals(-1, (repo.obtener() as ResultadoApi.ErrorServidor).codigo)
    }

    @Test fun sinInternet() = runTest {
        coEvery { api.climaActual(any(), any(), any(), any()) } throws IOException()
        assertEquals(ResultadoApi.SinConexion, repo.obtener())
    }

    @Test fun errorDelServicio() = runTest {
        coEvery { api.climaActual(any(), any(), any(), any()) } throws Datos.httpError(503, "")
        assertEquals(503, (repo.obtener() as ResultadoApi.ErrorServidor).codigo)
    }

    @Test fun descripcionesYConsejos() {
        assertEquals("Lluvia", ClimaReglas.descripcion(63))
        assertEquals("Tormenta", ClimaReglas.descripcion(95))
        assertEquals("Neblina", ClimaReglas.descripcion(45))
        assertEquals("Sin datos", ClimaReglas.descripcion(-1))
        assertEquals("Frío exterior: revisa la calefacción y cierra cortinas.", ClimaReglas.consejo(5.0, 50.0))
        assertEquals("Humedad exterior alta: vigila la cama y la ventilación.", ClimaReglas.consejo(20.0, 90.0))
        assertNull(ClimaReglas.consejo(20.0, 50.0))
    }
}
