package com.example.superpollo

import com.example.superpollo.domain.validation.Validadores
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class ValidadoresTest {
    @Test fun nombreVacioEsError() = assertNotNull(Validadores.nombre(""))
    @Test fun nombreConNumerosEsError() = assertNotNull(Validadores.nombre("Juan 123"))
    @Test fun nombreValido() = assertNull(Validadores.nombre("María José"))
    @Test fun correoInvalido() = assertNotNull(Validadores.correo("juan@"))
    @Test fun correoValido() = assertNull(Validadores.correo("juan@empresa.cl"))
    @Test fun telefonoChileno() {
        assertNull(Validadores.telefono("+56 9 1234 5678"))
        assertNotNull(Validadores.telefono("12345"))
    }
    @Test fun temperaturaFueraDeRango() = assertNotNull(Validadores.temperatura("80"))
    @Test fun temperaturaConComa() = assertNull(Validadores.temperatura("32,5"))
    @Test fun humedadNoNumerica() = assertNotNull(Validadores.humedad("abc"))
    @Test fun comentarioObligatorioParaOtra() {
        assertNotNull(Validadores.comentario("", obligatorio = true))
        assertNull(Validadores.comentario("", obligatorio = false))
    }
    @Test fun parsearDecimal() = assertEquals(32.5, Validadores.parsearDecimal("32,5")!!, 0.0)

    @Test fun passwordReglas() {
        assertNotNull(Validadores.password(""))
        assertNotNull(Validadores.password("abc12"))
        assertNotNull(Validadores.password("soloLetras"))
        assertNotNull(Validadores.password("12345678"))
        assertNull(Validadores.password("Pollo1234"))
    }
    @Test fun passwordObligatoriaEnLogin() {
        assertNotNull(Validadores.passwordObligatoria(""))
        assertNull(Validadores.passwordObligatoria("x"))
    }
    @Test fun confirmacionDebeCoincidir() {
        assertNotNull(Validadores.confirmacion("Pollo1234", ""))
        assertNotNull(Validadores.confirmacion("Pollo1234", "Pollo123"))
        assertNull(Validadores.confirmacion("Pollo1234", "Pollo1234"))
    }
    @Test fun codigoDeSeisDigitos() {
        assertNotNull(Validadores.codigo("12345"))
        assertNotNull(Validadores.codigo("12a456"))
        assertNull(Validadores.codigo("123456"))
    }
    @Test fun galponReglas() {
        assertNotNull(Validadores.nombreGalpon("G1"))
        assertNull(Validadores.nombreGalpon("Galpón 7"))
        assertNotNull(Validadores.sector(""))
        assertNotNull(Validadores.sector("12345678901"))
        assertNull(Validadores.sector("3A"))
        assertNotNull(Validadores.edadAve("0"))
        assertNotNull(Validadores.edadAve("43"))
        assertNotNull(Validadores.edadAve("2.5"))
        assertNull(Validadores.edadAve("21"))
    }
}
