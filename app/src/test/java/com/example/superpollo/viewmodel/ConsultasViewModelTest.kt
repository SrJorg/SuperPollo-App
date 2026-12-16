package com.example.superpollo.viewmodel

import com.example.superpollo.Datos
import com.example.superpollo.MainDispatcherRule
import com.example.superpollo.data.model.Clima
import com.example.superpollo.data.model.Rol
import com.example.superpollo.data.remote.ResultadoApi
import com.example.superpollo.data.repository.ClimaRepository
import com.example.superpollo.data.repository.GalponesRemoteRepository
import com.example.superpollo.data.repository.UsuariosRemoteRepository
import com.example.superpollo.ui.viewmodel.ClimaViewModel
import com.example.superpollo.ui.viewmodel.ContactosViewModel
import com.example.superpollo.ui.viewmodel.GalponesRemotosViewModel
import io.mockk.coEvery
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

class ConsultasViewModelTest {

    @get:Rule val main = MainDispatcherRule()

    private val clima = Clima("Santiago", 24.0, 40.0, 10.0, 0, "Despejado", null)

    @Test fun climaSeCargaBien() = runTest {
        val repo = mockk<ClimaRepository> { coEvery { obtener(any()) } returns ResultadoApi.Exito(clima) }
        val vm = ClimaViewModel(repo)
        vm.cargar()
        assertEquals(clima, vm.state.value.clima)
        assertFalse(vm.state.value.cargando)
    }

    @Test fun climaSinInternetYErrorDelServicio() = runTest {
        val repo = mockk<ClimaRepository>()
        coEvery { repo.obtener(any()) } returns ResultadoApi.SinConexion
        val vm = ClimaViewModel(repo)
        vm.cargar()
        assertEquals("Sin internet: no se pudo consultar el clima.", vm.state.value.error)
        coEvery { repo.obtener(any()) } returns ResultadoApi.ErrorServidor(503, "Error del servidor (503)")
        vm.cargar()
        assertNotNull(vm.state.value.error)
        assertNull(vm.state.value.clima)
    }

    @Test fun contactosMuestraSupervisores() = runTest {
        val repo = mockk<UsuariosRemoteRepository> {
            coEvery { obtenerPorRol(Rol.SUPERVISOR) } returns ResultadoApi.Exito(listOf(Datos.operario.copy(rol = Rol.SUPERVISOR)))
        }
        val vm = ContactosViewModel(repo)
        vm.cargar()
        assertEquals(1, vm.uiState.value.usuarios.size)
    }

    @Test fun contactosSinConexionMuestraElMotivo() = runTest {
        val repo = mockk<UsuariosRemoteRepository> { coEvery { obtenerPorRol(any()) } returns ResultadoApi.SinConexion }
        val vm = ContactosViewModel(repo)
        vm.cargar()
        assertEquals(ResultadoApi.SinConexion.mensajeUsuario, vm.uiState.value.error)
    }

    @Test fun servidorDeGalpones() = runTest {
        val repo = mockk<GalponesRemoteRepository> {
            every { galpones } returns flowOf(listOf(Datos.galpon))
        }
        coEvery { repo.sincronizar() } returns ResultadoApi.Exito(listOf(Datos.galpon))
        val vm = GalponesRemotosViewModel(repo)
        vm.actualizar()
        assertEquals(listOf(Datos.galpon), vm.uiState.value.galpones)
        assertNull(vm.uiState.value.error)
        coEvery { repo.sincronizar() } returns ResultadoApi.SinConexion
        vm.actualizar()
        assertEquals(ResultadoApi.SinConexion.mensajeUsuario, vm.uiState.value.error)
    }
}
