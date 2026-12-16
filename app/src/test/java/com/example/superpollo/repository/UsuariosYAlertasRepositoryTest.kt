package com.example.superpollo.repository

import com.example.superpollo.Datos
import com.example.superpollo.data.model.AccionRemota
import com.example.superpollo.data.model.Alerta
import com.example.superpollo.data.model.CambioRolRequest
import com.example.superpollo.data.model.ComentarioRequest
import com.example.superpollo.data.model.EstadoGalpon
import com.example.superpollo.data.model.Rol
import com.example.superpollo.data.model.TipoAccion
import com.example.superpollo.data.model.TipoAlerta
import com.example.superpollo.data.remote.AlertasApi
import com.example.superpollo.data.remote.ResultadoApi
import com.example.superpollo.data.remote.UsuariosApi
import com.example.superpollo.data.repository.AlertasRemoteRepository
import com.example.superpollo.data.repository.UsuariosRemoteRepository
import io.mockk.coEvery
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.IOException

class UsuariosYAlertasRepositoryTest {

    private val usuariosApi = mockk<UsuariosApi>()
    private val usuarios = UsuariosRemoteRepository(usuariosApi)
    private val alertasApi = mockk<AlertasApi>()
    private val alertas = AlertasRemoteRepository(alertasApi)

    private val alerta = Alerta("1-100-TEMPERATURA", 1, "Galpón 1", "1A", TipoAlerta.TEMPERATURA,
        "Temperatura fuera de rango", "35 °C", EstadoGalpon.CRITICO, 100, null)
    private val accion = AccionRemota(1, TipoAccion.REVISION, "ok", 100, "Carlos", Rol.OPERARIO)

    @Test fun listarYFiltrarUsuarios() = runTest {
        coEvery { usuariosApi.obtenerUsuarios() } returns listOf(Datos.admin, Datos.operario)
        coEvery { usuariosApi.obtenerPorRol(Rol.OPERARIO) } returns listOf(Datos.operario)
        assertEquals(2, (usuarios.listar() as ResultadoApi.Exito).datos.size)
        assertEquals(listOf(Datos.operario), (usuarios.obtenerPorRol(Rol.OPERARIO) as ResultadoApi.Exito).datos)
    }

    @Test fun cambiarRolYEliminar() = runTest {
        coEvery { usuariosApi.cambiarRol(1, CambioRolRequest(Rol.SUPERVISOR)) } returns Datos.operario.copy(rol = Rol.SUPERVISOR)
        coEvery { usuariosApi.eliminar(1) } just runs
        assertEquals(Rol.SUPERVISOR, (usuarios.cambiarRol(1, Rol.SUPERVISOR) as ResultadoApi.Exito).datos.rol)
        assertEquals(ResultadoApi.Exito(Unit), usuarios.eliminar(1))
    }

    @Test fun ultimoAdministradorNoSePuedeDegradar() = runTest {
        coEvery { usuariosApi.cambiarRol(7, any()) } throws Datos.httpError(400, """{"mensaje":"Debe quedar al menos un administrador"}""")
        assertEquals("Debe quedar al menos un administrador", usuarios.cambiarRol(7, Rol.OPERARIO).mensajeUsuario)
    }

    @Test fun obtenerYPublicarAlertas() = runTest {
        coEvery { alertasApi.obtenerAlertas() } returns listOf(alerta)
        coEvery { alertasApi.publicarAlerta(alerta) } returns alerta
        coEvery { alertasApi.marcarAtendida("1-100-TEMPERATURA") } throws IOException()
        assertEquals(listOf(alerta), (alertas.obtener() as ResultadoApi.Exito).datos)
        assertTrue(alertas.publicar(alerta))
        assertFalse(alertas.marcarAtendida("1-100-TEMPERATURA"))
    }

    @Test fun registrarAccionDevuelveElIdDelServidor() = runTest {
        coEvery { alertasApi.registrarAccion(accion) } returns accion.copy(id = 5)
        assertEquals(5L, alertas.registrarAccion(accion))
        coEvery { alertasApi.registrarAccion(accion) } throws IOException()
        assertNull(alertas.registrarAccion(accion))
    }

    @Test fun editarYEliminarAccion() = runTest {
        coEvery { alertasApi.editarAccion(5, ComentarioRequest("nuevo")) } returns accion.copy(id = 5, comentario = "nuevo")
        coEvery { alertasApi.eliminarAccion(5) } just runs
        assertEquals("nuevo", (alertas.editarAccion(5, "nuevo") as ResultadoApi.Exito).datos.comentario)
        assertEquals(ResultadoApi.Exito(Unit), alertas.eliminarAccion(5))
    }
}
