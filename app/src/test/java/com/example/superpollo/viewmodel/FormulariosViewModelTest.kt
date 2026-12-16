package com.example.superpollo.viewmodel

import com.example.superpollo.Datos
import com.example.superpollo.MainDispatcherRule
import com.example.superpollo.data.model.Accion
import com.example.superpollo.data.model.EstadoGalpon
import com.example.superpollo.data.model.Medicion
import com.example.superpollo.data.model.PerfilUsuario
import com.example.superpollo.data.model.PerfilRequest
import com.example.superpollo.data.model.Rol
import com.example.superpollo.data.model.SesionUsuario
import com.example.superpollo.data.model.TipoAccion
import com.example.superpollo.data.remote.ResultadoApi
import com.example.superpollo.data.repository.AuthRepository
import com.example.superpollo.data.repository.SuperPolloRepository
import com.example.superpollo.ui.viewmodel.AccionFormViewModel
import com.example.superpollo.ui.viewmodel.MedicionFormViewModel
import com.example.superpollo.ui.viewmodel.PerfilFormViewModel
import com.example.superpollo.ui.viewmodel.ResultadoMedicion
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

class FormulariosViewModelTest {

    @get:Rule val main = MainDispatcherRule()
    private val repo = mockk<SuperPolloRepository>(relaxed = true)
    private val auth = mockk<AuthRepository>()

    @Test fun otraAccionExigeComentario() = runTest {
        val vm = AccionFormViewModel(repo)
        vm.onTipoChange(TipoAccion.OTRA)
        vm.confirmar(1, "Carlos", Rol.OPERARIO) { }
        assertNotNull(vm.state.value.errorComentario)
        assertEquals(1, vm.state.value.intentosFallidos)
        coVerify(exactly = 0) { repo.registrarAccion(any(), any(), any(), any(), any()) }
    }

    @Test fun comentarioSeLimitaA200() {
        val vm = AccionFormViewModel(repo)
        vm.onComentarioChange("x".repeat(250))
        assertEquals(200, vm.state.value.comentario.length)
        vm.onTipoChange(TipoAccion.OTRA)
        assertNull(vm.state.value.errorComentario)
    }

    @Test fun registrarAccionCorrecta() = runTest {
        val guardada = Accion(5, 1, TipoAccion.REVISION, "ok", 1L, "Carlos", Rol.OPERARIO)
        coEvery { repo.registrarAccion(1, TipoAccion.REVISION, "ok", "Carlos", Rol.OPERARIO) } returns guardada
        val vm = AccionFormViewModel(repo)
        vm.onComentarioChange(" ok ")
        var resultado: Accion? = null
        vm.confirmar(1, "Carlos", Rol.OPERARIO) { resultado = it }
        assertEquals(guardada, resultado)
        assertFalse(vm.state.value.guardando)
    }

    @Test fun errorAlGuardarAccion() = runTest {
        coEvery { repo.registrarAccion(any(), any(), any(), any(), any()) } throws IllegalStateException("BD")
        val vm = AccionFormViewModel(repo)
        vm.confirmar(1, "Carlos", Rol.OPERARIO) { }
        assertNotNull(vm.state.value.errorGuardado)
        assertFalse(vm.state.value.guardando)
    }

    @Test fun medicionValidaLosCampos() = runTest {
        val vm = MedicionFormViewModel(repo)
        vm.onTemperaturaChange("80")
        vm.onHumedadChange("abc")
        vm.guardar(1) { }
        assertNotNull(vm.state.value.errorTemperatura)
        assertNotNull(vm.state.value.errorHumedad)
    }

    @Test fun medicionCriticaGeneraAlertas() = runTest {
        coEvery { repo.obtenerGalpon(1) } returns Datos.galpon // 10 días: rango 26-30 °C
        coEvery { repo.agregarMedicion(1, 35.0, 80.0) } returns Medicion(3, 1, 35.0, 80.0, 100L)
        val vm = MedicionFormViewModel(repo)
        vm.onTemperaturaChange("35")
        vm.onHumedadChange("80")
        var r: ResultadoMedicion? = null
        vm.guardar(1) { r = it }
        assertEquals(EstadoGalpon.CRITICO, r!!.estado)
        assertEquals(2, r!!.alertas.size)
    }

    @Test fun medicionDeGalponEliminado() = runTest {
        coEvery { repo.obtenerGalpon(9) } returns null
        val vm = MedicionFormViewModel(repo)
        vm.onTemperaturaChange("28")
        vm.onHumedadChange("60")
        vm.guardar(9) { }
        assertEquals("El galpón ya no existe.", vm.state.value.errorGuardado)
    }

    @Test fun errorAlGuardarMedicion() = runTest {
        coEvery { repo.obtenerGalpon(1) } throws IllegalStateException()
        val vm = MedicionFormViewModel(repo)
        vm.onTemperaturaChange("28,5")
        vm.onHumedadChange("60")
        vm.guardar(1) { }
        assertNotNull(vm.state.value.errorGuardado)
    }

    private fun perfilVm(): PerfilFormViewModel {
        every { repo.perfil } returns flowOf(PerfilUsuario("Valentina Díaz", "admin@agropollo.cl", "+56912345677", "Mañana"))
        every { auth.sesion } returns flowOf(SesionUsuario(7, Rol.ADMINISTRADOR))
        return PerfilFormViewModel(repo, auth)
    }

    @Test fun perfilSePrecargaDesdeDataStore() {
        val vm = perfilVm()
        assertEquals("Valentina Díaz", vm.state.value.nombre)
        assertEquals("Mañana", vm.state.value.turno)
    }

    @Test fun perfilInvalidoNoSeEnvia() = runTest {
        val vm = perfilVm()
        vm.onNombreChange("A1")
        vm.onCorreoChange("x")
        vm.onTelefonoChange("1")
        vm.onTurnoChange("")
        vm.guardar { }
        coVerify(exactly = 0) { auth.actualizarPerfil(any(), any()) }
        assertEquals(1, vm.state.value.intentosFallidos)
    }

    @Test fun perfilSeGuardaEnElServidor() = runTest {
        coEvery { auth.actualizarPerfil(7, PerfilRequest("Valentina Díaz", "admin@agropollo.cl", "+56912345677", "Tarde")) } returns
            ResultadoApi.Exito(Datos.admin)
        val vm = perfilVm()
        vm.onTurnoChange("Tarde")
        var ok = false
        vm.guardar { ok = true }
        org.junit.Assert.assertTrue(ok)
    }

    @Test fun perfilRechazadoPorElServidor() = runTest {
        coEvery { auth.actualizarPerfil(any(), any()) } returns
            ResultadoApi.ErrorServidor(409, "El correo ya está registrado", mapOf("correo" to "El correo ya está registrado"))
        val vm = perfilVm()
        vm.guardar { }
        assertEquals("El correo ya está registrado", vm.state.value.errorCorreo)
        assertFalse(vm.state.value.guardando)
    }

    @Test fun perfilSinSesionSeGuardaSoloEnElTelefono() = runTest {
        every { repo.perfil } returns flowOf(PerfilUsuario("Ana Pérez", "ana@agropollo.cl", "+56912345678", "Noche"))
        every { auth.sesion } returns flowOf(null)
        val vm = PerfilFormViewModel(repo, auth)
        var ok = false
        vm.guardar { ok = true }
        org.junit.Assert.assertTrue(ok)
        coVerify { repo.guardarPerfil(PerfilUsuario("Ana Pérez", "ana@agropollo.cl", "+56912345678", "Noche")) }
    }

    @Test fun perfilErrorInesperado() = runTest {
        coEvery { auth.actualizarPerfil(any(), any()) } throws IllegalStateException()
        val vm = perfilVm()
        vm.guardar { }
        assertNotNull(vm.state.value.errorGuardado)
    }
}
