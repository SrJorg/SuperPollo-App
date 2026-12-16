package com.example.superpollo.repository

import com.example.superpollo.Datos
import com.example.superpollo.data.remote.ResultadoApi
import com.example.superpollo.data.remote.llamarApi
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class LlamarApiTest {

    @Test fun exitoDevuelveLosDatos() = runTest {
        val r = llamarApi { 5 }
        assertEquals(ResultadoApi.Exito(5), r)
        assertNull(r.mensajeUsuario)
    }

    @Test fun errorDelServidorTraeMensajeYCampos() = runTest {
        val r = llamarApi<Int> {
            throw Datos.httpError(400, """{"status":400,"mensaje":"Hay campos con errores","errores":{"correo":"Ingresa un correo válido"}}""")
        }
        r as ResultadoApi.ErrorServidor
        assertEquals(400, r.codigo)
        assertEquals("Hay campos con errores", r.mensajeUsuario)
        assertEquals("Ingresa un correo válido", r.errores["correo"])
    }

    @Test fun errorSinCuerpoUsaMensajeGenerico() = runTest {
        val r = llamarApi<Int> { throw Datos.httpError(500, "no es json") } as ResultadoApi.ErrorServidor
        assertEquals("Error del servidor (500)", r.mensaje)
        assertTrue(r.errores.isEmpty())
    }

    @Test fun sinRedEsSinConexion() = runTest {
        val r = llamarApi<Int> { throw IOException("sin red") }
        assertEquals(ResultadoApi.SinConexion, r)
        assertTrue(r.mensajeUsuario!!.contains("conectar"))
    }

    @Test fun otraExcepcionEsRespuestaInesperada() = runTest {
        val r = llamarApi<Int> { throw IllegalStateException("x") } as ResultadoApi.ErrorServidor
        assertEquals(-1, r.codigo)
    }

    @Test(expected = CancellationException::class)
    fun laCancelacionNoSeTraga() = runTest {
        llamarApi<Int> { throw CancellationException("cancelado") }
    }
}
