package com.example.superpollo.viewmodel

import com.example.superpollo.MainDispatcherRule
import com.example.superpollo.data.model.Accion
import com.example.superpollo.data.model.Alerta
import com.example.superpollo.data.model.EstadoGalpon
import com.example.superpollo.data.model.PerfilUsuario
import com.example.superpollo.data.model.Rol
import com.example.superpollo.data.model.SesionUsuario
import com.example.superpollo.data.model.TipoAccion
import com.example.superpollo.data.model.TipoAlerta
import com.example.superpollo.data.remote.ResultadoApi
import com.example.superpollo.data.repository.AlertasRemoteRepository
import com.example.superpollo.data.repository.GalponesRemoteRepository
import com.example.superpollo.data.repository.GalponesSeed
import com.example.superpollo.data.repository.SuperPolloRepository
import com.example.superpollo.ui.viewmodel.MainViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class MainViewModelTest {

    @get:Rule val main = MainDispatcherRule()

    private val ahora = 1_800_000_000_000L
    private val sesion = MutableStateFlow<SesionUsuario?>(SesionUsuario(1, Rol.OPERARIO))
    private val acciones = MutableStateFlow<List<Accion>>(emptyList())

    private val repo = mockk<SuperPolloRepository>(relaxed = true) {
        every { sesion } returns this@MainViewModelTest.sesion
        every { perfil } returns MutableStateFlow(PerfilUsuario("Carlos Muñoz", "c@a.cl", "+56912345671", "Mañana"))
        every { notificacionesActivas } returns MutableStateFlow(true)
        every { galpones } returns MutableStateFlow(GalponesSeed.galpones)
        every { mediciones } returns MutableStateFlow(GalponesSeed.medicionesIniciales(ahora))
        every { atendidas } returns MutableStateFlow(emptyMap())
        every { acciones } returns this@MainViewModelTest.acciones
        every { fotos } returns MutableStateFlow(emptyMap())
    }
    private val alertasRemoto = mockk<AlertasRemoteRepository>()
    private val galponesRemoto = mockk<GalponesRemoteRepository>()

    private val accion = Accion(3, 2, TipoAccion.REVISION, "ok", ahora, "Carlos Muñoz", Rol.OPERARIO)

    private fun alerta(clave: String, atendida: Long? = null) =
        Alerta(clave, 2, "Galpón 2", "1B", TipoAlerta.TEMPERATURA, "Temperatura fuera de rango", "35 °C", EstadoGalpon.CRITICO, ahora, atendida)

    private fun crear(servidorOk: Boolean = true): MainViewModel {
        coEvery { galponesRemoto.sincronizar() } returns if (servidorOk) ResultadoApi.Exito(GalponesSeed.galpones) else ResultadoApi.SinConexion
        coEvery { alertasRemoto.obtener() } returns if (servidorOk) ResultadoApi.Exito(emptyList()) else ResultadoApi.SinConexion
        coEvery { alertasRemoto.registrarAccion(any()) } returns if (servidorOk) 50L else null
        coEvery { alertasRemoto.marcarAtendida(any()) } returns servidorOk
        coEvery { alertasRemoto.publicar(any()) } returns servidorOk
        return MainViewModel(repo, alertasRemoto, galponesRemoto)
    }

    @Test fun estadoDeLaSesion() = runTest {
        val vm = crear()
        val s = vm.uiState.value
        assertTrue(s.sesionCargada)
        assertEquals(Rol.OPERARIO, s.rol)
        assertEquals(1, s.idUsuario)
        assertEquals("Carlos", s.nombreVisible)
        sesion.value = null
        assertNull(vm.uiState.value.rol)
        coVerify { repo.inicializar() }
    }

    @Test fun calculaResumenesAlertasEIndicadores() = runTest {
        val vm = crear()
        assertEquals(6, vm.resumenes.value.size)
        assertEquals(6, vm.indicadores.value.total)
        assertTrue(vm.alertas.value.isNotEmpty())
        assertTrue(vm.eventos.value.isNotEmpty())
    }

    @Test fun sinServidorAvisaAlUsuario() = runTest {
        val vm = crear(servidorOk = false)
        assertTrue(vm.mensajes.first().startsWith("Sin conexión con el servidor de galpones"))
    }

    @Test fun completarTareaRegistraYSincroniza() = runTest {
        coEvery { repo.registrarAccion(any(), any(), any(), any(), any()) } returns accion
        val vm = crear()
        val alerta = vm.alertas.value.first()
        vm.completarTarea(alerta)
        coVerify { repo.registrarAccion(alerta.idGalpon, TipoAccion.REVISION, any(), "Carlos Muñoz", Rol.OPERARIO) }
        coVerify { repo.asignarIdRemoto(3, 50) }
        coVerify { alertasRemoto.marcarAtendida(alerta.clave) }
    }

    @Test fun accionQueNoLlegaAlServidorSeAvisa() = runTest {
        val vm = crear(servidorOk = false)
        vm.mensajes.first() // aviso de galpones al abrir
        vm.sincronizarAccion(accion)
        assertEquals("La acción se guardó en el teléfono, pero no se pudo enviar al servidor.", vm.mensajes.first())
        coVerify(exactly = 0) { repo.asignarIdRemoto(any(), any()) }
    }

    @Test fun publicarAlertasFallidasSeAvisa() = runTest {
        val vm = crear(servidorOk = false)
        vm.mensajes.first()
        vm.publicarAlertas(listOf(alerta("a"), alerta("b")))
        assertEquals("2 alerta(s) quedaron solo en el teléfono: no se pudieron enviar al servidor.", vm.mensajes.first())
    }

    @Test fun editarAccionSincronizadaVaAlServidor() = runTest {
        val vm = crear()
        coEvery { alertasRemoto.editarAccion(50, "nuevo") } returns ResultadoApi.SinConexion
        var error: String? = "x"
        vm.editarAccion(accion.copy(idRemoto = 50), "nuevo") { error = it }
        assertEquals(ResultadoApi.SinConexion.mensajeUsuario, error)
        coVerify(exactly = 0) { repo.editarComentario(any(), any()) }

        vm.editarAccion(accion, "solo local") { error = it }
        assertNull(error)
        coVerify { repo.editarComentario(3, "solo local") }
    }

    @Test fun eliminarAccion() = runTest {
        val vm = crear()
        coEvery { alertasRemoto.eliminarAccion(50) } returns ResultadoApi.ErrorServidor(404, "Acción 50 no existe")
        coEvery { alertasRemoto.eliminarAccion(51) } returns ResultadoApi.SinConexion
        coEvery { alertasRemoto.eliminarAccion(52) } returns ResultadoApi.ErrorServidor(500, "Error del servidor (500)")
        val errores = mutableListOf<String?>()
        vm.eliminarAccion(accion.copy(idRemoto = 50)) { errores += it } // ya no existía: igual se borra
        vm.eliminarAccion(accion.copy(id = 4, idRemoto = 51)) { errores += it }
        vm.eliminarAccion(accion.copy(id = 5, idRemoto = 52)) { errores += it }
        vm.eliminarAccion(accion.copy(id = 6)) { errores += it }
        assertEquals(listOf(null, ResultadoApi.SinConexion.mensajeUsuario, "Error del servidor (500)", null), errores)
        coVerify { repo.eliminarAccion(3) }
        coVerify { repo.eliminarAccion(6) }
        coVerify(exactly = 0) { repo.eliminarAccion(4) }
    }

    @Test fun sondeoAvisaAlertasNuevasYPerdidaDeConexion() = runTest {
        val vm = crear()
        val nuevas = mutableListOf<Alerta>()
        val mensajes = mutableListOf<String>()
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.alertaNueva.collect { nuevas += it } }
        backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) { vm.mensajes.collect { mensajes += it } }

        coEvery { alertasRemoto.obtener() } returns ResultadoApi.Exito(listOf(alerta("x"), alerta("y", atendida = 1L)))
        vm.sondearUnaVez()
        assertEquals(listOf("x"), nuevas.map { it.clave }) // la atendida no avisa
        vm.sondearUnaVez()
        assertEquals(1, nuevas.size) // ya vista: no se repite

        coEvery { alertasRemoto.obtener() } returns ResultadoApi.SinConexion
        vm.sondearUnaVez()
        vm.sondearUnaVez() // segunda falla: no se repite el aviso
        assertEquals(1, mensajes.size)
        assertTrue(mensajes[0].startsWith("Sin conexión con el servidor de alertas"))

        coEvery { alertasRemoto.obtener() } returns ResultadoApi.Exito(emptyList())
        vm.sondearUnaVez()
        assertEquals("Conexión con el servidor de alertas recuperada.", mensajes.last())
    }

    @Test fun iniciarYDetenerSondeo() = runTest {
        val vm = crear()
        vm.iniciarSondeo()
        vm.detenerSondeo()
        coVerify(atLeast = 2) { alertasRemoto.obtener() } // una al abrir y otra del sondeo
    }

    @Test fun operacionesSimples() = runTest {
        val vm = crear()
        vm.cerrarSesion()
        vm.setNotificaciones(false)
        vm.guardarFoto(1, "/no/existe.jpg")
        coVerify { repo.cerrarSesion() }
        coVerify { repo.guardarNotificaciones(false) }
        coVerify { repo.guardarFoto(1, "/no/existe.jpg") }
    }
}
