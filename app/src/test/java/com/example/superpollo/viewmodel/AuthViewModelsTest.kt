package com.example.superpollo.viewmodel

import com.example.superpollo.Datos
import com.example.superpollo.MainDispatcherRule
import com.example.superpollo.data.remote.ResultadoApi
import com.example.superpollo.data.repository.AuthRepository
import com.example.superpollo.ui.viewmodel.LoginViewModel
import com.example.superpollo.ui.viewmodel.RecuperarViewModel
import com.example.superpollo.ui.viewmodel.RegistroViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class AuthViewModelsTest {

    @get:Rule val main = MainDispatcherRule()
    private val auth = mockk<AuthRepository>()

    @Test fun loginConCamposVaciosNoLlamaAlServidor() = runTest {
        val vm = LoginViewModel(auth)
        vm.iniciarSesion()
        val s = vm.state.value
        assertNotNull(s.errorCorreo)
        assertNotNull(s.errorPassword)
        assertEquals(1, s.intentosFallidos)
        coVerify(exactly = 0) { auth.login(any(), any()) }
    }

    @Test fun loginCorrecto() = runTest {
        coEvery { auth.login("admin@agropollo.cl", "Pollo1234") } returns ResultadoApi.Exito(Datos.admin)
        val vm = LoginViewModel(auth)
        vm.onCorreoChange(" admin@agropollo.cl ")
        vm.onPasswordChange("Pollo1234")
        vm.iniciarSesion()
        val s = vm.state.value
        assertFalse(s.cargando)
        assertNull(s.errorGeneral)
        assertEquals("", s.password)
    }

    @Test fun loginIncorrectoMuestraElMensajeDelServidor() = runTest {
        coEvery { auth.login(any(), any()) } returns ResultadoApi.ErrorServidor(401, "Correo o contraseña incorrectos")
        val vm = LoginViewModel(auth)
        vm.onCorreoChange("admin@agropollo.cl")
        vm.onPasswordChange("mala")
        vm.iniciarSesion()
        assertEquals("Correo o contraseña incorrectos", vm.state.value.errorGeneral)
        vm.onPasswordChange("otra")
        assertNull(vm.state.value.errorGeneral)
    }

    @Test fun loginSinConexion() = runTest {
        coEvery { auth.login(any(), any()) } returns ResultadoApi.SinConexion
        val vm = LoginViewModel(auth)
        vm.onCorreoChange("admin@agropollo.cl")
        vm.onPasswordChange("Pollo1234")
        vm.iniciarSesion()
        assertEquals(ResultadoApi.SinConexion.mensajeUsuario, vm.state.value.errorGeneral)
    }

    @Test fun loginErrorDeCampoDelServidor() = runTest {
        coEvery { auth.login(any(), any()) } returns Datos.errorCampos("correo" to "Correo no válido para el servidor")
        val vm = LoginViewModel(auth)
        vm.onCorreoChange("a@b.cl")
        vm.onPasswordChange("x")
        vm.iniciarSesion()
        assertEquals("Correo no válido para el servidor", vm.state.value.errorCorreo)
    }

    private fun registroCompleto() = RegistroViewModel(auth).apply {
        onNombreChange("Carlos Muñoz")
        onCorreoChange("carlos@agropollo.cl")
        onTelefonoChange("+56 9 1234 5678")
        onTurnoChange("Mañana")
        onPasswordChange("Pollo1234")
        onConfirmacionChange("Pollo1234")
    }

    @Test fun registroValidaTodosLosCampos() = runTest {
        val vm = RegistroViewModel(auth)
        vm.onPasswordChange("abc")
        vm.onConfirmacionChange("abd")
        vm.registrar()
        val s = vm.state.value
        listOf(s.errorNombre, s.errorCorreo, s.errorTelefono, s.errorTurno, s.errorPassword, s.errorConfirmacion)
            .forEach { assertNotNull(it) }
        coVerify(exactly = 0) { auth.registrar(any()) }
    }

    @Test fun cambiarPasswordRevalidaLaConfirmacion() {
        val vm = RegistroViewModel(auth)
        vm.onPasswordChange("Pollo1234")
        assertNull(vm.state.value.errorConfirmacion)
        vm.onConfirmacionChange("Pollo1234")
        vm.onPasswordChange("Pollo12345")
        assertEquals("Las contraseñas no coinciden", vm.state.value.errorConfirmacion)
    }

    @Test fun registroExitoso() = runTest {
        coEvery { auth.registrar(any()) } returns ResultadoApi.Exito(Datos.operario)
        val vm = registroCompleto()
        vm.registrar()
        assertNull(vm.state.value.errorGeneral)
        coVerify { auth.registrar(match { it.nombre == "Carlos Muñoz" && it.turno == "Mañana" }) }
    }

    @Test fun registroCorreoDuplicado() = runTest {
        coEvery { auth.registrar(any()) } returns ResultadoApi.ErrorServidor(409, "El correo ya está registrado", mapOf("correo" to "El correo ya está registrado"))
        val vm = registroCompleto()
        vm.registrar()
        assertEquals("El correo ya está registrado", vm.state.value.errorCorreo)
        assertEquals("El correo ya está registrado", vm.state.value.errorGeneral)
    }

    @Test fun recuperarFlujoCompleto() = runTest {
        coEvery { auth.solicitarCodigo("admin@agropollo.cl") } returns ResultadoApi.Exito(Unit)
        coEvery { auth.restablecer("admin@agropollo.cl", "123456", "Nueva1234") } returns ResultadoApi.Exito(Unit)
        val vm = RecuperarViewModel(auth)
        vm.onCorreoChange("admin@agropollo.cl")
        vm.solicitarCodigo()
        assertEquals(2, vm.state.value.paso)
        assertNotNull(vm.state.value.mensaje)

        vm.onCodigoChange("12a3456")
        assertEquals("123456", vm.state.value.codigo)
        vm.onPasswordChange("Nueva1234")
        vm.onConfirmacionChange("Nueva1234")
        var listo = false
        vm.restablecer { listo = true }
        org.junit.Assert.assertTrue(listo)
    }

    @Test fun recuperarConCorreoInvalidoNoAvanza() = runTest {
        val vm = RecuperarViewModel(auth)
        vm.onCorreoChange("malo")
        vm.solicitarCodigo()
        assertEquals(1, vm.state.value.paso)
        assertNotNull(vm.state.value.errorCorreo)
    }

    @Test fun recuperarSinConexionYVolverAlPaso1() = runTest {
        coEvery { auth.solicitarCodigo(any()) } returns ResultadoApi.SinConexion
        val vm = RecuperarViewModel(auth)
        vm.onCorreoChange("a@b.cl")
        vm.solicitarCodigo()
        assertEquals(1, vm.state.value.paso)
        assertNotNull(vm.state.value.errorGeneral)
        vm.volverAlPaso1()
        assertNull(vm.state.value.errorGeneral)
    }

    @Test fun restablecerConCodigoVencido() = runTest {
        coEvery { auth.solicitarCodigo(any()) } returns ResultadoApi.Exito(Unit)
        coEvery { auth.restablecer(any(), any(), any()) } returns
            ResultadoApi.ErrorServidor(400, "Código inválido o vencido", mapOf("codigo" to "Código inválido o vencido"))
        val vm = RecuperarViewModel(auth)
        vm.onCorreoChange("a@b.cl")
        vm.solicitarCodigo()
        vm.onCodigoChange("000000")
        vm.onPasswordChange("Nueva1234")
        vm.onConfirmacionChange("Nueva1234")
        var listo = false
        vm.restablecer { listo = true }
        assertFalse(listo)
        assertEquals("Código inválido o vencido", vm.state.value.errorCodigo)
    }

    @Test fun restablecerValidaAntesDeEnviar() = runTest {
        val vm = RecuperarViewModel(auth)
        vm.restablecer { }
        val s = vm.state.value
        assertNotNull(s.errorCodigo)
        assertNotNull(s.errorPassword)
        assertNotNull(s.errorConfirmacion)
    }
}
