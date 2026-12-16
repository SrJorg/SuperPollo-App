package com.example.superpollo.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.superpollo.data.model.Accion
import com.example.superpollo.data.model.AccionRemota
import com.example.superpollo.data.model.Alerta
import com.example.superpollo.data.model.Evento
import com.example.superpollo.data.model.Galpon
import com.example.superpollo.data.model.Medicion
import com.example.superpollo.data.model.TipoAccion
import com.example.superpollo.data.remote.ResultadoApi
import com.example.superpollo.data.repository.AlertasRemoteRepository
import com.example.superpollo.data.repository.GalponesRemoteRepository
import com.example.superpollo.data.repository.SuperPolloRepository
import com.example.superpollo.domain.Indicadores
import com.example.superpollo.domain.Reglas
import com.example.superpollo.ui.model.GalponResumen
import kotlinx.coroutines.Job
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.io.File

/** ViewModel compartido: sesión iniciada y datos derivados que consumen todas las pantallas. */
class MainViewModel(
    private val repo: SuperPolloRepository,
    private val alertasRemoto: AlertasRemoteRepository,
    private val galponesRemoto: GalponesRemoteRepository
) : ViewModel() {

    private var sondeo: Job? = null
    private var clavesVistas: Set<String>? = null

    private val _alertaNueva = MutableSharedFlow<Alerta>()

    val alertaNueva: SharedFlow<Alerta> = _alertaNueva.asSharedFlow()

    /** Avisos para el usuario (por ejemplo, cuando algo no se pudo enviar al servidor). Se muestran en un Snackbar. */
    private val _mensajes = Channel<String>(Channel.BUFFERED)
    val mensajes: Flow<String> = _mensajes.receiveAsFlow()

    /** null = todavía no se sabe; false = el último intento de sondeo falló. */
    private var servidorAlertasOk: Boolean? = null

    private fun <T> Flow<T>.estado(inicial: T): StateFlow<T> =
        stateIn(viewModelScope, SharingStarted.Eagerly, inicial)

    val uiState: StateFlow<MainUiState> =
        combine(repo.sesion, repo.perfil, repo.notificacionesActivas) { s, p, n ->
            MainUiState(rol = s?.rol, perfil = p, notificacionesActivas = n, idUsuario = s?.idUsuario, sesionCargada = true)
        }
            .estado(MainUiState())

    val galpones: StateFlow<List<Galpon>> = repo.galpones.estado(emptyList())

    val mediciones: StateFlow<List<Medicion>> = repo.mediciones.estado(emptyList())

    val resumenes: StateFlow<List<GalponResumen>> =
        combine(galpones, mediciones) { g, m -> Reglas.armarResumenes(g, m) }
            .estado(emptyList())

    val alertas: StateFlow<List<Alerta>> =
        combine(resumenes, repo.atendidas) { r, a -> Reglas.generarAlertas(r, a) }
            .estado(emptyList())

    val acciones: StateFlow<List<Accion>> = repo.acciones.estado(emptyList())

    val eventos: StateFlow<List<Evento>> =
        combine(galpones, acciones, alertas) { g, a, al -> Reglas.construirEventos(g, a, al) }
            .estado(emptyList())

    val indicadores: StateFlow<Indicadores> =
        combine(galpones, resumenes, mediciones) { g, r, m -> Reglas.indicadores(g, r, m) }
            .estado(Indicadores(0, 0, 0, 0, 0, 0))

    val fotos: StateFlow<Map<Int, String>> = repo.fotos.estado(emptyMap())

    init {
        viewModelScope.launch {
            repo.inicializar()
            // Al abrir la app se traen los galpones del servidor (si no hay conexión, queda lo de Room).
            val r = galponesRemoto.sincronizar()
            if (r !is ResultadoApi.Exito) {
                _mensajes.send("Sin conexión con el servidor de galpones. Se muestran los últimos datos guardados en el teléfono.")
            }
        }
        viewModelScope.launch {
            val r = alertasRemoto.obtener()
            if (r is ResultadoApi.Exito) clavesVistas = r.datos.map { it.clave }.toSet()
        }
    }

    fun cerrarSesion() {
        detenerSondeo()
        viewModelScope.launch { repo.cerrarSesion() }
    }

    /** Edita el comentario de una acción propia (en el servidor si ya se había sincronizado). */
    fun editarAccion(accion: Accion, comentario: String, onResultado: (String?) -> Unit) {
        viewModelScope.launch {
            val idRemoto = accion.idRemoto
            val error = if (idRemoto != null) alertasRemoto.editarAccion(idRemoto, comentario).mensajeUsuario else null
            if (error == null) repo.editarComentario(accion.id, comentario)
            onResultado(error)
        }
    }

    /** Elimina una acción propia del teléfono y del servidor. */
    fun eliminarAccion(accion: Accion, onResultado: (String?) -> Unit) {
        viewModelScope.launch {
            val idRemoto = accion.idRemoto
            val resultado = idRemoto?.let { alertasRemoto.eliminarAccion(it) }
            // Si el servidor ya no la tenía (404) igual se borra del teléfono.
            val error = when (resultado) {
                null, is ResultadoApi.Exito -> null
                is ResultadoApi.ErrorServidor -> if (resultado.codigo == 404) null else resultado.mensajeUsuario
                ResultadoApi.SinConexion -> resultado.mensajeUsuario
            }
            if (error == null) repo.eliminarAccion(accion.id)
            onResultado(error)
        }
    }

    /** Completar una tarea = registrar una revisión sobre el galpón, lo que atiende sus alertas. */
    fun completarTarea(alerta: Alerta) {
        val estado = uiState.value
        val claves = clavesVigentes(alerta.idGalpon)
        viewModelScope.launch {
            val accion = repo.registrarAccion(
                idGalpon = alerta.idGalpon,
                tipo = TipoAccion.REVISION,
                comentario = "Tarea completada desde la lista de tareas (${alerta.titulo}).",
                autor = estado.autor,
                rol = estado.rol
            )
            enviarAlServidor(accion, claves)
        }
    }

    fun guardarFoto(idGalpon: Int, ruta: String) {
        val anterior = fotos.value[idGalpon]
        viewModelScope.launch {
            repo.guardarFoto(idGalpon, ruta)
            if (anterior != null && anterior != ruta) File(anterior).delete()
        }
    }

    fun setNotificaciones(activas: Boolean) {
        viewModelScope.launch { repo.guardarNotificaciones(activas) }
    }

    fun publicarAlertas(alertas: List<Alerta>) {
        viewModelScope.launch {
            val fallidas = alertas.count { !alertasRemoto.publicar(it) }
            if (fallidas > 0) {
                _mensajes.send("$fallidas alerta(s) quedaron solo en el teléfono: no se pudieron enviar al servidor.")
            }
        }
    }

    fun iniciarSondeo() {
        sondeo?.cancel()
        sondeo = viewModelScope.launch {
            while (true) {
                sondearUnaVez()
                delay(10_000)
            }
        }
    }

    /** Una vuelta del sondeo: avisa las alertas nuevas del servidor o la pérdida de conexión. */
    suspend fun sondearUnaVez() {
        val r = alertasRemoto.obtener()
        if (r is ResultadoApi.Exito) {
            val vistas = clavesVistas
            if (vistas != null) {
                r.datos.filter { it.clave !in vistas && it.atendidaEn == null }
                    .forEach { _alertaNueva.emit(it) }
            }
            clavesVistas = r.datos.map { it.clave }.toSet()
            if (servidorAlertasOk == false) _mensajes.send("Conexión con el servidor de alertas recuperada.")
            servidorAlertasOk = true
        } else {
            // Se avisa solo cuando cambia el estado de la conexión.
            if (servidorAlertasOk != false) {
                _mensajes.send("Sin conexión con el servidor de alertas. No llegarán avisos nuevos hasta que vuelva.")
            }
            servidorAlertasOk = false
        }
    }

    fun detenerSondeo() { sondeo?.cancel() }

    /** Envía al servidor una acción ya guardada en Room y marca sus alertas como atendidas. */
    fun sincronizarAccion(accion: Accion) {
        val claves = clavesVigentes(accion.idGalpon)
        viewModelScope.launch { enviarAlServidor(accion, claves) }
    }

    /** Alertas vigentes del galpón según su última medición. */
    private fun clavesVigentes(idGalpon: Int): List<String> =
        alertas.value.filter { it.idGalpon == idGalpon }.map { it.clave }

    private suspend fun enviarAlServidor(accion: Accion, claves: List<String>) {
        val idRemoto = alertasRemoto.registrarAccion(
            AccionRemota(accion.idGalpon, accion.tipo, accion.comentario, accion.fechaHora, accion.autor, accion.rol)
        )
        if (idRemoto != null) repo.asignarIdRemoto(accion.id, idRemoto)
        val alertasSinEnviar = claves.count { !alertasRemoto.marcarAtendida(it) }
        if (idRemoto == null || alertasSinEnviar > 0) {
            _mensajes.send("La acción se guardó en el teléfono, pero no se pudo enviar al servidor.")
        }
    }
}
