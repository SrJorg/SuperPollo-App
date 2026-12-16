package com.example.superpollo.repository

import com.example.superpollo.data.local.AccionDao
import com.example.superpollo.data.local.AlertaAtendidaDao
import com.example.superpollo.data.local.FotoGalponDao
import com.example.superpollo.data.local.GalponDao
import com.example.superpollo.data.local.LocalStore
import com.example.superpollo.data.local.MedicionDao
import com.example.superpollo.data.model.Accion
import com.example.superpollo.data.model.AlertaAtendida
import com.example.superpollo.data.model.FotoGalpon
import com.example.superpollo.data.model.Medicion
import com.example.superpollo.data.model.PerfilUsuario
import com.example.superpollo.data.model.Rol
import com.example.superpollo.data.model.TipoAccion
import com.example.superpollo.data.repository.EjecutorTransaccion
import com.example.superpollo.data.repository.GalponesSeed
import com.example.superpollo.data.repository.SuperPolloRepository
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Test

class SuperPolloRepositoryTest {

    private val store = mockk<LocalStore>(relaxed = true)
    private val medicionDao = mockk<MedicionDao>(relaxed = true)
    private val accionDao = mockk<AccionDao>(relaxed = true)
    private val atendidaDao = mockk<AlertaAtendidaDao>(relaxed = true)
    private val fotoDao = mockk<FotoGalponDao>(relaxed = true)
    private val galponDao = mockk<GalponDao>(relaxed = true)

    /** En los tests la "transacción" solo ejecuta el bloque. */
    private val sinTransaccion = object : EjecutorTransaccion {
        override suspend fun <R> ejecutar(bloque: suspend () -> R): R = bloque()
    }

    private fun repo() = SuperPolloRepository(store, sinTransaccion, medicionDao, accionDao, atendidaDao, fotoDao, galponDao)

    @Test fun primeraEjecucionCargaElSeed() = runTest {
        coEvery { galponDao.contar() } returns 0
        coEvery { medicionDao.contar() } returns 0
        repo().inicializar()
        coVerify { galponDao.guardarTodos(GalponesSeed.galpones) }
        coVerify { medicionDao.insertarTodas(any()) }
    }

    @Test fun siYaHayDatosNoRepiteElSeed() = runTest {
        coEvery { galponDao.contar() } returns 6
        coEvery { medicionDao.contar() } returns 30
        repo().inicializar()
        coVerify(exactly = 0) { galponDao.guardarTodos(any()) }
        coVerify(exactly = 0) { medicionDao.insertarTodas(any()) }
    }

    @Test fun agregarMedicionDevuelveElIdAsignado() = runTest {
        coEvery { medicionDao.insertar(any()) } returns 42L
        val m = repo().agregarMedicion(1, 30.0, 60.0)
        assertEquals(42, m.id)
        assertEquals(1, m.idGalpon)
    }

    @Test fun registrarAccionMarcaLasAlertasDeLaUltimaMedicion() = runTest {
        coEvery { medicionDao.ultimaDeGalpon(1) } returns Medicion(1, 1, 35.0, 70.0, 100L)
        coEvery { accionDao.insertar(any()) } returns 9L
        val atendidas = slot<List<AlertaAtendida>>()
        coEvery { atendidaDao.insertarTodas(capture(atendidas)) } returns Unit

        val accion = repo().registrarAccion(1, TipoAccion.VENTILACION, "Abrí cortinas", "Carlos", Rol.OPERARIO)

        assertEquals(9L, accion.id)
        assertEquals(listOf("1-100-TEMPERATURA", "1-100-HUMEDAD"), atendidas.captured.map { it.clave })
    }

    @Test fun registrarAccionSinMedicionesNoMarcaAlertas() = runTest {
        coEvery { medicionDao.ultimaDeGalpon(2) } returns null
        coEvery { accionDao.insertar(any()) } returns 1L
        repo().registrarAccion(2, TipoAccion.REVISION, "", "Carlos", Rol.OPERARIO)
        coVerify { atendidaDao.insertarTodas(emptyList()) }
    }

    @Test fun flujosTransformanLosDatosDeRoom() = runTest {
        every { atendidaDao.obtenerTodas() } returns flowOf(listOf(AlertaAtendida("a", 5L)))
        every { fotoDao.obtenerTodas() } returns flowOf(listOf(FotoGalpon(1, "/foto.jpg")))
        every { accionDao.obtenerTodas() } returns flowOf(emptyList<Accion>())
        val r = repo()
        assertEquals(mapOf("a" to 5L), r.atendidas.first())
        assertEquals(mapOf(1 to "/foto.jpg"), r.fotos.first())
    }

    @Test fun operacionesSimplesDelegan() = runTest {
        val r = repo()
        r.obtenerGalpon(1)
        r.asignarIdRemoto(1, 5)
        r.editarComentario(1, "nuevo")
        r.eliminarAccion(1)
        r.guardarFoto(1, "/f.jpg")
        r.guardarPerfil(PerfilUsuario("Ana"))
        r.guardarNotificaciones(true)
        r.cerrarSesion()
        coVerify { galponDao.obtenerPorId(1) }
        coVerify { accionDao.asignarIdRemoto(1, 5) }
        coVerify { accionDao.actualizarComentario(1, "nuevo") }
        coVerify { accionDao.eliminar(1) }
        coVerify { fotoDao.guardar(FotoGalpon(1, "/f.jpg")) }
        coVerify { store.guardarPerfil(PerfilUsuario("Ana")) }
        coVerify { store.guardarNotificaciones(true) }
        coVerify { store.cerrarSesion() }
    }
}
