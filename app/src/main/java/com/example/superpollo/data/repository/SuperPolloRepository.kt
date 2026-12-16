package com.example.superpollo.data.repository

import androidx.room.withTransaction
import com.example.superpollo.data.local.AccionDao
import com.example.superpollo.data.local.AlertaAtendidaDao
import com.example.superpollo.data.local.FotoGalponDao
import com.example.superpollo.data.local.GalponDao
import com.example.superpollo.data.local.LocalStore
import com.example.superpollo.data.local.MedicionDao
import com.example.superpollo.data.local.SuperPolloDatabase
import com.example.superpollo.data.model.Accion
import com.example.superpollo.data.model.AlertaAtendida
import com.example.superpollo.data.model.FotoGalpon
import com.example.superpollo.data.model.Galpon
import com.example.superpollo.data.model.Medicion
import com.example.superpollo.data.model.PerfilUsuario
import com.example.superpollo.data.model.Rol
import com.example.superpollo.data.model.SesionUsuario
import com.example.superpollo.data.model.TipoAccion
import com.example.superpollo.domain.Reglas
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Ejecuta un bloque dentro de una transacción de base de datos. */
interface EjecutorTransaccion {
    suspend fun <R> ejecutar(bloque: suspend () -> R): R
}

/** Transacción de Room. */
class TransaccionRoom(private val baseDatos: SuperPolloDatabase) : EjecutorTransaccion {
    override suspend fun <R> ejecutar(bloque: suspend () -> R): R = baseDatos.withTransaction { bloque() }
}

/** Única puerta de acceso a los datos locales para los ViewModels. */
class SuperPolloRepository(
    private val store: LocalStore,
    private val transaccion: EjecutorTransaccion,
    private val medicionDao: MedicionDao,
    private val accionDao: AccionDao,
    private val alertaAtendidaDao: AlertaAtendidaDao,
    private val fotoGalponDao: FotoGalponDao,
    private val galponDao: GalponDao
) {

    /** Room es la fuente de los galpones; el seed solo se usa en la primera ejecución. */
    val galpones: Flow<List<Galpon>> = galponDao.observarTodos()

    val mediciones: Flow<List<Medicion>> = medicionDao.obtenerTodas()
    val acciones: Flow<List<Accion>> = accionDao.obtenerTodas()
    val atendidas: Flow<Map<String, Long>> =
        alertaAtendidaDao.obtenerTodas().map { lista ->
            lista.associate { it.clave to it.atendidaEn }
        }

    val fotos: Flow<Map<Int, String>> =
        fotoGalponDao.obtenerTodas().map { lista ->
            lista.associate { it.idGalpon to it.ruta }
        }
    val perfil: Flow<PerfilUsuario> = store.perfil
    val notificacionesActivas: Flow<Boolean> = store.notificacionesActivas
    val sesion: Flow<SesionUsuario?> = store.sesion

    /** Primera ejecución: guarda el historial inicial para que la app no parta vacía. */
    suspend fun inicializar() {
        if (galponDao.contar() == 0) {
            galponDao.guardarTodos(GalponesSeed.galpones)
        }
        if (medicionDao.contar() == 0) {
            medicionDao.insertarTodas(GalponesSeed.medicionesIniciales(System.currentTimeMillis()))
        }
    }

    suspend fun obtenerGalpon(idGalpon: Int): Galpon? = galponDao.obtenerPorId(idGalpon)

    suspend fun agregarMedicion(idGalpon: Int, temperatura: Double, humedad: Double): Medicion {
        val nueva = Medicion(
            idGalpon = idGalpon,
            temperatura = temperatura,
            humedad = humedad,
            fechaHora = System.currentTimeMillis()
            )
        val id = medicionDao.insertar(nueva)
        return nueva.copy(id = id.toInt())
    }

    /**
     * Registra la acción y marca como atendidas las alertas vigentes del galpón
     * (las de la última medición).
     */
    suspend fun registrarAccion(
        idGalpon: Int,
        tipo: TipoAccion,
        comentario: String,
        autor: String,
        rol: Rol?
    ): Accion {
        val ahora = System.currentTimeMillis()
        val nueva = Accion(
            idGalpon = idGalpon,
            tipo = tipo,
            comentario = comentario,
            fechaHora = ahora,
            autor = autor,
            rol = rol
            )
        val claves = medicionDao.ultimaDeGalpon(idGalpon)?.let(Reglas::clavesDeMedicion) ?: emptyList()

        val id = transaccion.ejecutar {
            val idAccion = accionDao.insertar(nueva)
            alertaAtendidaDao.insertarTodas(claves.map { AlertaAtendida(it, ahora) })
            idAccion
        }

        return nueva.copy(id = id)
    }

    suspend fun asignarIdRemoto(idAccion: Long, idRemoto: Long) =
        accionDao.asignarIdRemoto(idAccion, idRemoto)

    suspend fun editarComentario(idAccion: Long, comentario: String) =
        accionDao.actualizarComentario(idAccion, comentario)

    suspend fun eliminarAccion(idAccion: Long) = accionDao.eliminar(idAccion)

    suspend fun guardarFoto(idGalpon: Int, ruta: String) =
        fotoGalponDao.guardar(FotoGalpon(idGalpon, ruta))
    suspend fun guardarPerfil(perfil: PerfilUsuario) =
        store.guardarPerfil(perfil)
    suspend fun cerrarSesion() = store.cerrarSesion()
    suspend fun guardarNotificaciones(activas: Boolean) =
        store.guardarNotificaciones(activas)
}
