package com.example.superpollo.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.superpollo.data.model.Galpon
import com.example.superpollo.data.model.GalponRequest
import com.example.superpollo.data.model.Rol
import com.example.superpollo.data.model.UsuarioRemoto
import com.example.superpollo.data.remote.ResultadoApi
import com.example.superpollo.data.repository.GalponesRemoteRepository
import com.example.superpollo.data.repository.UsuariosRemoteRepository
import com.example.superpollo.domain.validation.Validadores
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GestionGalponesState(
    val galpones: List<Galpon> = emptyList(),
    val cargando: Boolean = false,
    val error: String? = null
)

/** Lista de galpones para el Administrador: sincroniza con el servidor y permite eliminar. */
class GestionGalponesViewModel(private val repo: GalponesRemoteRepository) : ViewModel() {

    private val cargando = MutableStateFlow(false)
    private val error = MutableStateFlow<String?>(null)

    val state: StateFlow<GestionGalponesState> =
        combine(repo.galpones, cargando, error) { g, c, e -> GestionGalponesState(g, c, e) }
            .stateIn(viewModelScope, SharingStarted.Eagerly, GestionGalponesState())

    fun sincronizar() {
        viewModelScope.launch {
            cargando.value = true
            error.value = repo.sincronizar().mensajeUsuario
            cargando.value = false
        }
    }

    fun eliminar(galpon: Galpon, onResultado: (String) -> Unit) {
        viewModelScope.launch {
            val r = repo.eliminar(galpon.idGalpon)
            onResultado(r.mensajeUsuario ?: "${galpon.nomGalpon} eliminado")
        }
    }
}

data class GalponFormState(
    val idGalpon: Int? = null,
    val nombre: String = "",
    val sector: String = "",
    val edad: String = "",
    val errorNombre: String? = null,
    val errorSector: String? = null,
    val errorEdad: String? = null,
    val guardando: Boolean = false,
    val errorGuardado: String? = null,
    val intentosFallidos: Int = 0
) {
    val esEdicion: Boolean get() = idGalpon != null
}

/** Crear (idGalpon = null) o editar un galpón en galpones-service. */
class GalponFormViewModel(private val repo: GalponesRemoteRepository) : ViewModel() {

    private val _state = MutableStateFlow(GalponFormState())
    val state: StateFlow<GalponFormState> = _state.asStateFlow()

    private var cargado = false

    /** Precarga los datos del galpón a editar (solo la primera vez). */
    fun cargar(galpon: Galpon?) {
        if (cargado) return
        cargado = true
        if (galpon != null) {
            _state.value = GalponFormState(
                idGalpon = galpon.idGalpon,
                nombre = galpon.nomGalpon,
                sector = galpon.idSector,
                edad = galpon.edadAve.toString()
            )
        }
    }

    fun onNombreChange(v: String) = _state.update { it.copy(nombre = v, errorNombre = Validadores.nombreGalpon(v)) }
    fun onSectorChange(v: String) = _state.update { it.copy(sector = v.uppercase(), errorSector = Validadores.sector(v)) }
    fun onEdadChange(v: String) = _state.update { it.copy(edad = v, errorEdad = Validadores.edadAve(v)) }

    fun guardar(onExito: (Galpon) -> Unit) {
        val s = _state.value
        if (s.guardando) return
        val eN = Validadores.nombreGalpon(s.nombre)
        val eS = Validadores.sector(s.sector)
        val eE = Validadores.edadAve(s.edad)
        if (eN != null || eS != null || eE != null) {
            _state.update {
                it.copy(errorNombre = eN, errorSector = eS, errorEdad = eE, intentosFallidos = it.intentosFallidos + 1)
            }
            return
        }
        _state.update { it.copy(guardando = true, errorGuardado = null) }
        viewModelScope.launch {
            val datos = GalponRequest(s.nombre.trim(), s.sector.trim(), s.edad.trim().toInt())
            val id = s.idGalpon
            val r = if (id == null) repo.crear(datos) else repo.editar(id, datos)
            if (r is ResultadoApi.Exito) {
                _state.update { it.copy(guardando = false) }
                onExito(r.datos)
            } else {
                val campos = r.erroresDeCampo()
                _state.update {
                    it.copy(
                        guardando = false,
                        errorGuardado = r.mensajeUsuario,
                        errorNombre = campos["nomGalpon"] ?: it.errorNombre,
                        errorSector = campos["idSector"] ?: it.errorSector,
                        errorEdad = campos["edadAve"] ?: it.errorEdad,
                        intentosFallidos = it.intentosFallidos + 1
                    )
                }
            }
        }
    }
}

data class GestionUsuariosState(
    val usuarios: List<UsuarioRemoto> = emptyList(),
    val cargando: Boolean = false,
    val error: String? = null
)

/** El Administrador ve todos los usuarios, cambia su rol o los elimina. */
class GestionUsuariosViewModel(private val repo: UsuariosRemoteRepository) : ViewModel() {

    private val _state = MutableStateFlow(GestionUsuariosState())
    val state: StateFlow<GestionUsuariosState> = _state.asStateFlow()

    fun cargar() {
        viewModelScope.launch {
            _state.update { it.copy(cargando = true, error = null) }
            when (val r = repo.listar()) {
                is ResultadoApi.Exito -> _state.update { it.copy(usuarios = r.datos, cargando = false) }
                else -> _state.update { it.copy(cargando = false, error = r.mensajeUsuario) }
            }
        }
    }

    fun cambiarRol(usuario: UsuarioRemoto, rol: Rol, onResultado: (String) -> Unit) {
        if (usuario.rol == rol) return
        viewModelScope.launch {
            val r = repo.cambiarRol(usuario.idUsuario, rol)
            if (r is ResultadoApi.Exito) {
                _state.update { s -> s.copy(usuarios = s.usuarios.map { if (it.idUsuario == usuario.idUsuario) r.datos else it }) }
                onResultado("${usuario.nombre} ahora es ${rol.titulo}")
            } else {
                onResultado(r.mensajeUsuario ?: "No se pudo cambiar el rol")
            }
        }
    }

    fun eliminar(usuario: UsuarioRemoto, onResultado: (String) -> Unit) {
        viewModelScope.launch {
            val r = repo.eliminar(usuario.idUsuario)
            if (r is ResultadoApi.Exito) {
                _state.update { s -> s.copy(usuarios = s.usuarios.filterNot { it.idUsuario == usuario.idUsuario }) }
                onResultado("${usuario.nombre} eliminado")
            } else {
                onResultado(r.mensajeUsuario ?: "No se pudo eliminar")
            }
        }
    }
}
