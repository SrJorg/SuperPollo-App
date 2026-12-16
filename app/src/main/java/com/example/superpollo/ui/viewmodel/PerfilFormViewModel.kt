package com.example.superpollo.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.superpollo.data.model.PerfilUsuario
import com.example.superpollo.data.model.PerfilRequest
import com.example.superpollo.data.remote.ResultadoApi
import com.example.superpollo.data.repository.AuthRepository
import com.example.superpollo.data.repository.SuperPolloRepository
import com.example.superpollo.domain.validation.Validadores
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class PerfilFormState(
    val nombre: String = "",
    val correo: String = "",
    val telefono: String = "",
    val turno: String = "",
    val errorNombre: String? = null,
    val errorCorreo: String? = null,
    val errorTelefono: String? = null,
    val errorTurno: String? = null,
    val guardando: Boolean = false,
    val intentosFallidos: Int = 0,
    val errorGuardado: String? = null
)

/** Formulario "Mi perfil": se precarga con lo guardado en DataStore y se guarda en usuarios-service. */
class PerfilFormViewModel(
    private val repo: SuperPolloRepository,
    private val auth: AuthRepository
) : ViewModel() {

    val turnos = listOf("Mañana", "Tarde", "Noche")

    private val _state = MutableStateFlow(PerfilFormState())
    val state: StateFlow<PerfilFormState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val p = repo.perfil.first()
            _state.update { it.copy(nombre = p.nombre, correo = p.correo, telefono = p.telefono, turno = p.turno) }
        }
    }

    fun onNombreChange(v: String) = _state.update { it.copy(nombre = v, errorNombre = Validadores.nombre(v)) }
    fun onCorreoChange(v: String) = _state.update { it.copy(correo = v, errorCorreo = Validadores.correo(v)) }
    fun onTelefonoChange(v: String) = _state.update { it.copy(telefono = v, errorTelefono = Validadores.telefono(v)) }
    fun onTurnoChange(v: String) = _state.update { it.copy(turno = v, errorTurno = Validadores.turno(v)) }

    fun guardar(onExito: () -> Unit) {
        val s = _state.value
        if (s.guardando) return
        val eN = Validadores.nombre(s.nombre)
        val eC = Validadores.correo(s.correo)
        val eT = Validadores.telefono(s.telefono)
        val eU = Validadores.turno(s.turno)
        if (listOf(eN, eC, eT, eU).any { it != null }) {
            _state.update {
                it.copy(
                    errorNombre = eN, errorCorreo = eC, errorTelefono = eT, errorTurno = eU,
                    intentosFallidos = it.intentosFallidos + 1
                )
            }
            return
        }
        _state.update { it.copy(guardando = true, errorGuardado = null) }
        viewModelScope.launch {
            try {
                val idUsuario = auth.sesion.first()?.idUsuario
                if (idUsuario == null) {
                    // Sin sesión: se guarda solo en el teléfono.
                    repo.guardarPerfil(PerfilUsuario(s.nombre.trim(), s.correo.trim(), s.telefono.trim(), s.turno))
                    onExito()
                    return@launch
                }
                val r = auth.actualizarPerfil(
                    idUsuario,
                    PerfilRequest(s.nombre.trim(), s.correo.trim(), s.telefono.trim(), s.turno)
                )
                if (r is ResultadoApi.Exito) {
                    onExito()
                } else {
                    val campos = r.erroresDeCampo()
                    _state.update {
                        it.copy(
                            errorGuardado = r.mensajeUsuario,
                            errorNombre = campos["nombre"] ?: it.errorNombre,
                            errorCorreo = campos["correo"] ?: it.errorCorreo,
                            errorTelefono = campos["telefono"] ?: it.errorTelefono,
                            errorTurno = campos["turno"] ?: it.errorTurno,
                            intentosFallidos = it.intentosFallidos + 1
                        )
                    }
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(errorGuardado = "No se pudo guardar el perfil. Inténtalo de nuevo.") }
            } finally {
                _state.update { it.copy(guardando = false) }
            }
        }
    }
}
