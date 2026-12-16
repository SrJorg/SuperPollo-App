package com.example.superpollo.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.superpollo.data.model.Accion
import com.example.superpollo.data.model.Rol
import com.example.superpollo.data.model.TipoAccion
import com.example.superpollo.data.repository.SuperPolloRepository
import com.example.superpollo.domain.validation.Validadores
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class AccionFormState(
    val tipo: TipoAccion? = TipoAccion.REVISION,
    val comentario: String = "",
    val errorTipo: String? = null,
    val errorComentario: String? = null,
    val guardando: Boolean = false,
    val intentosFallidos: Int = 0,
    val errorGuardado: String? = null
)

/** Formulario "Registrar acción": estado + validación. La pantalla solo dibuja. */
class AccionFormViewModel(private val repo: SuperPolloRepository) : ViewModel() {

    private val _state = MutableStateFlow(AccionFormState())
    val state: StateFlow<AccionFormState> = _state.asStateFlow()

    private var comentarioTocado = false

    fun onTipoChange(tipo: TipoAccion) = _state.update {
        it.copy(
            tipo = tipo,
            errorTipo = null,
            errorComentario = if (comentarioTocado) Validadores.comentario(it.comentario, tipo == TipoAccion.OTRA) else null
        )
    }

    fun onComentarioChange(texto: String) {
        comentarioTocado = true
        _state.update {
            val limitado = texto.take(Validadores.MAX_COMENTARIO)
            it.copy(
                comentario = limitado,
                errorComentario = Validadores.comentario(limitado, it.tipo == TipoAccion.OTRA)
            )
        }
    }

    fun confirmar(idGalpon: Int, autor: String, rol: Rol?, onExito: (Accion) -> Unit) {
        val s = _state.value
        if (s.guardando) return
        val errorTipo = Validadores.tipoSeleccionado(s.tipo != null)
        val errorComentario = Validadores.comentario(s.comentario, s.tipo == TipoAccion.OTRA)
        if (errorTipo != null || errorComentario != null) {
            comentarioTocado = true
            _state.update {
                it.copy(errorTipo = errorTipo, errorComentario = errorComentario, intentosFallidos = it.intentosFallidos + 1)
            }
            return
        }
        val tipo = s.tipo ?: return
        _state.update { it.copy(guardando = true, errorGuardado = null) }
        viewModelScope.launch {
            try {
                val accion = repo.registrarAccion(idGalpon, tipo, s.comentario.trim(), autor, rol)
                onExito(accion)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(errorGuardado = "No se pudo guardar la acción. Inténtalo de nuevo.") }
            } finally {
                _state.update { it.copy(guardando = false) }
            }
        }
    }
}
