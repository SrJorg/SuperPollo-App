package com.example.superpollo.repository

import com.example.superpollo.Datos
import com.example.superpollo.data.local.LocalStore
import com.example.superpollo.data.model.LoginRequest
import com.example.superpollo.data.model.MensajeRespuesta
import com.example.superpollo.data.model.PerfilRequest
import com.example.superpollo.data.model.RecuperarRequest
import com.example.superpollo.data.model.RegistroRequest
import com.example.superpollo.data.model.RestablecerRequest
import com.example.superpollo.data.remote.AuthApi
import com.example.superpollo.data.remote.ResultadoApi
import com.example.superpollo.data.remote.UsuariosApi
import com.example.superpollo.data.repository.AuthRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class AuthRepositoryTest {

    private val authApi = mockk<AuthApi>()
    private val usuariosApi = mockk<UsuariosApi>()
    private val store = mockk<LocalStore>(relaxed = true)
    private val repo = AuthRepository(authApi, usuariosApi, store)

    @Test fun loginCorrectoGuardaLaSesion() = runTest {
        coEvery { authApi.login(LoginRequest("admin@agropollo.cl", "Pollo1234")) } returns Datos.admin
        val r = repo.login("admin@agropollo.cl", "Pollo1234")
        assertEquals(ResultadoApi.Exito(Datos.admin), r)
        coVerify { store.guardarSesion(Datos.admin) }
    }

    @Test fun loginIncorrectoNoGuardaSesion() = runTest {
        coEvery { authApi.login(any()) } throws Datos.httpError(401, """{"mensaje":"Correo o contraseña incorrectos"}""")
        val r = repo.login("admin@agropollo.cl", "mala") as ResultadoApi.ErrorServidor
        assertEquals(401, r.codigo)
        coVerify(exactly = 0) { store.guardarSesion(any()) }
    }

    @Test fun registroExitosoGuardaSesion() = runTest {
        val datos = RegistroRequest("Carlos Muñoz", "carlos.munoz@agropollo.cl", "+56912345671", "Mañana", "Pollo1234")
        coEvery { authApi.registro(datos) } returns Datos.operario
        assertTrue(repo.registrar(datos) is ResultadoApi.Exito)
        coVerify { store.guardarSesion(Datos.operario) }
    }

    @Test fun solicitarCodigoSinRed() = runTest {
        coEvery { authApi.recuperar(RecuperarRequest("a@b.cl")) } throws IOException()
        assertEquals(ResultadoApi.SinConexion, repo.solicitarCodigo("a@b.cl"))
    }

    @Test fun solicitarCodigoYRestablecer() = runTest {
        coEvery { authApi.recuperar(any()) } returns MensajeRespuesta("ok")
        coEvery { authApi.restablecer(RestablecerRequest("a@b.cl", "123456", "Nueva1234")) } returns MensajeRespuesta("ok")
        assertEquals(ResultadoApi.Exito(Unit), repo.solicitarCodigo("a@b.cl"))
        assertEquals(ResultadoApi.Exito(Unit), repo.restablecer("a@b.cl", "123456", "Nueva1234"))
    }

    @Test fun actualizarPerfilGuardaLosDatosNuevos() = runTest {
        val datos = PerfilRequest("Valentina Díaz", "admin@agropollo.cl", "+56911111111", "Tarde")
        val nuevo = Datos.admin.copy(telefono = "+56911111111", turno = "Tarde")
        coEvery { usuariosApi.actualizarPerfil(7, datos) } returns nuevo
        assertEquals(ResultadoApi.Exito(nuevo), repo.actualizarPerfil(7, datos))
        coVerify { store.guardarSesion(nuevo) }
    }

    @Test fun cerrarSesionLimpiaElStore() = runTest {
        repo.cerrarSesion()
        coVerify { store.cerrarSesion() }
    }
}
