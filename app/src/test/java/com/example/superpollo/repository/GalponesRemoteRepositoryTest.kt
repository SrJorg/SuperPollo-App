package com.example.superpollo.repository

import com.example.superpollo.Datos
import com.example.superpollo.data.local.GalponDao
import com.example.superpollo.data.model.GalponRequest
import com.example.superpollo.data.remote.GalponesApi
import com.example.superpollo.data.remote.ResultadoApi
import com.example.superpollo.data.repository.GalponesRemoteRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.IOException

class GalponesRemoteRepositoryTest {

    private val dao = mockk<GalponDao>(relaxed = true) {
        every { observarTodos() } returns flowOf(listOf(Datos.galpon))
    }
    private val api = mockk<GalponesApi>()
    private val repo = GalponesRemoteRepository(dao, api)
    private val datos = GalponRequest("Galpón 1", "1A", 10)

    @Test fun sincronizarReemplazaRoomConLoDelServidor() = runTest {
        coEvery { api.obtenerGalpones() } returns listOf(Datos.galpon)
        assertEquals(ResultadoApi.Exito(listOf(Datos.galpon)), repo.sincronizar())
        coVerify { dao.reemplazarTodos(listOf(Datos.galpon)) }
    }

    @Test fun sinConexionNoTocaRoom() = runTest {
        coEvery { api.obtenerGalpones() } throws IOException()
        assertEquals(ResultadoApi.SinConexion, repo.sincronizar())
        coVerify(exactly = 0) { dao.reemplazarTodos(any()) }
    }

    @Test fun crearGuardaEnRoom() = runTest {
        coEvery { api.crear(datos) } returns Datos.galpon
        repo.crear(datos)
        coVerify { dao.guardarTodos(listOf(Datos.galpon)) }
    }

    @Test fun crearDuplicadoNoGuarda() = runTest {
        coEvery { api.crear(datos) } throws Datos.httpError(409, """{"mensaje":"Ya existe"}""")
        val r = repo.crear(datos) as ResultadoApi.ErrorServidor
        assertEquals(409, r.codigo)
        coVerify(exactly = 0) { dao.guardarTodos(any()) }
    }

    @Test fun editarActualizaRoom() = runTest {
        coEvery { api.actualizar(1, datos) } returns Datos.galpon
        repo.editar(1, datos)
        coVerify { dao.guardarTodos(listOf(Datos.galpon)) }
    }

    @Test fun eliminarBorraDeRoomSoloSiElServidorAcepta() = runTest {
        coEvery { api.eliminar(1) } just runs
        coEvery { api.eliminar(2) } throws IOException()
        repo.eliminar(1)
        repo.eliminar(2)
        coVerify(exactly = 1) { dao.eliminar(1) }
        coVerify(exactly = 0) { dao.eliminar(2) }
    }
}
