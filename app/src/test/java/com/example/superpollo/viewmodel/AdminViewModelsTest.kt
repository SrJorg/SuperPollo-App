package com.example.superpollo.viewmodel

import com.example.superpollo.Datos
import com.example.superpollo.MainDispatcherRule
import com.example.superpollo.data.model.Galpon
import com.example.superpollo.data.model.GalponRequest
import com.example.superpollo.data.model.Rol
import com.example.superpollo.data.remote.ResultadoApi
import com.example.superpollo.data.repository.GalponesRemoteRepository
import com.example.superpollo.data.repository.UsuariosRemoteRepository
import com.example.superpollo.ui.viewmodel.GalponFormViewModel
import com.example.superpollo.ui.viewmodel.GestionGalponesViewModel
import com.example.superpollo.ui.viewmodel.GestionUsuariosViewModel
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class AdminViewModelsTest {

    @get:Rule val main = MainDispatcherRule()

    private val enRoom = MutableStateFlow(listOf(Datos.galpon))
    private val galpones = mockk<GalponesRemoteRepository> { every { galpones } returns enRoom }
    private val usuarios = mockk<UsuariosRemoteRepository>()

    @Test fun listaLosGalponesDeRoomYMuestraErrorDeSincronizacion() = runTest {
        coEvery { galpones.sincronizar() } returns ResultadoApi.SinConexion
        val vm = GestionGalponesViewModel(galpones)
        vm.sincronizar()
        val s = vm.state.value
        assertEquals(listOf(Datos.galpon), s.galpones)
        assertFalse(s.cargando)
        assertEquals(ResultadoApi.SinConexion.mensajeUsuario, s.error)
    }

    @Test fun eliminarGalponAvisaElResultado() = runTest {
        coEvery { galpones.eliminar(1) } returns ResultadoApi.Exito(Unit)
        coEvery { galpones.eliminar(2) } returns ResultadoApi.ErrorServidor(404, "Galpón 2 no existe")
        val vm = GestionGalponesViewModel(galpones)
        val mensajes = mutableListOf<String>()
        vm.eliminar(Datos.galpon) { mensajes += it }
        vm.eliminar(Galpon(2, "Galpón 2", "1B", 5)) { mensajes += it }
        assertEquals(listOf("Galpón 1 eliminado", "Galpón 2 no existe"), mensajes)
    }

    @Test fun nuevoGalponValidaYCrea() = runTest {
        val creado = Galpon(8, "Galpón 8", "4A", 3)
        coEvery { galpones.crear(GalponRequest("Galpón 8", "4A", 3)) } returns ResultadoApi.Exito(creado)
        val vm = GalponFormViewModel(galpones)
        vm.cargar(null)
        assertFalse(vm.state.value.esEdicion)
        vm.guardar { }
        assertNotNull(vm.state.value.errorNombre)

        vm.onNombreChange("Galpón 8")
        vm.onSectorChange("4a")
        vm.onEdadChange("3")
        assertEquals("4A", vm.state.value.sector)
        var resultado: Galpon? = null
        vm.guardar { resultado = it }
        assertEquals(creado, resultado)
    }

    @Test fun editarPrecargaYMuestraErroresDelServidor() = runTest {
        coEvery { galpones.editar(1, any()) } returns ResultadoApi.ErrorServidor(400, "Hay campos con errores",
            mapOf("nomGalpon" to "Ya existe", "idSector" to "Sector inválido", "edadAve" to "Edad inválida"))
        val vm = GalponFormViewModel(galpones)
        vm.cargar(Datos.galpon)
        vm.cargar(Galpon(9, "Otro", "9Z", 1)) // la segunda vez no reemplaza lo cargado
        val s = vm.state.value
        assertTrue(s.esEdicion)
        assertEquals("Galpón 1", s.nombre)
        vm.guardar { }
        val e = vm.state.value
        assertEquals("Ya existe", e.errorNombre)
        assertEquals("Sector inválido", e.errorSector)
        assertEquals("Edad inválida", e.errorEdad)
        assertEquals("Hay campos con errores", e.errorGuardado)
        assertFalse(e.guardando)
    }

    @Test fun cargarUsuarios() = runTest {
        coEvery { usuarios.listar() } returns ResultadoApi.Exito(listOf(Datos.admin, Datos.operario))
        val vm = GestionUsuariosViewModel(usuarios)
        vm.cargar()
        assertEquals(2, vm.state.value.usuarios.size)
        assertNull(vm.state.value.error)
    }

    @Test fun cargarUsuariosSinConexion() = runTest {
        coEvery { usuarios.listar() } returns ResultadoApi.SinConexion
        val vm = GestionUsuariosViewModel(usuarios)
        vm.cargar()
        assertNotNull(vm.state.value.error)
    }

    @Test fun cambiarRolActualizaLaLista() = runTest {
        coEvery { usuarios.listar() } returns ResultadoApi.Exito(listOf(Datos.admin, Datos.operario))
        coEvery { usuarios.cambiarRol(1, Rol.SUPERVISOR) } returns ResultadoApi.Exito(Datos.operario.copy(rol = Rol.SUPERVISOR))
        val vm = GestionUsuariosViewModel(usuarios)
        vm.cargar()
        var mensaje = ""
        vm.cambiarRol(Datos.operario, Rol.SUPERVISOR) { mensaje = it }
        assertEquals("Carlos Muñoz ahora es Supervisor", mensaje)
        assertEquals(Rol.SUPERVISOR, vm.state.value.usuarios.first { it.idUsuario == 1 }.rol)
    }

    @Test fun cambiarAlMismoRolNoLlamaAlServidor() = runTest {
        val vm = GestionUsuariosViewModel(usuarios)
        vm.cambiarRol(Datos.operario, Rol.OPERARIO) { }
        coVerify(exactly = 0) { usuarios.cambiarRol(any(), any()) }
    }

    @Test fun cambiarRolRechazado() = runTest {
        coEvery { usuarios.cambiarRol(7, Rol.OPERARIO) } returns ResultadoApi.ErrorServidor(400, "Debe quedar al menos un administrador")
        val vm = GestionUsuariosViewModel(usuarios)
        var mensaje = ""
        vm.cambiarRol(Datos.admin, Rol.OPERARIO) { mensaje = it }
        assertEquals("Debe quedar al menos un administrador", mensaje)
    }

    @Test fun eliminarUsuario() = runTest {
        coEvery { usuarios.listar() } returns ResultadoApi.Exito(listOf(Datos.admin, Datos.operario))
        coEvery { usuarios.eliminar(1) } returns ResultadoApi.Exito(Unit)
        coEvery { usuarios.eliminar(7) } returns ResultadoApi.SinConexion
        val vm = GestionUsuariosViewModel(usuarios)
        vm.cargar()
        val mensajes = mutableListOf<String>()
        vm.eliminar(Datos.operario) { mensajes += it }
        vm.eliminar(Datos.admin) { mensajes += it }
        assertEquals(listOf(Datos.admin), vm.state.value.usuarios)
        assertEquals("Carlos Muñoz eliminado", mensajes[0])
        assertEquals(ResultadoApi.SinConexion.mensajeUsuario, mensajes[1])
    }
}
