package com.example.superpollo.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.superpollo.data.model.Rol
import com.example.superpollo.data.model.UsuarioRemoto
import com.example.superpollo.data.remote.ResultadoApi
import com.example.superpollo.data.repository.UsuariosRemoteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ContactosUiState(
    val usuarios: List<UsuarioRemoto> = emptyList(),
    val cargando: Boolean = false,
    val error: String? = null
)

class ContactosViewModel(
    private val repository: UsuariosRemoteRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(ContactosUiState())
    val uiState: StateFlow<ContactosUiState> = _uiState.asStateFlow()

    fun cargar() {
        viewModelScope.launch {
            _uiState.update { it.copy(cargando = true, error = null) }
            when (val r = repository.obtenerPorRol(Rol.SUPERVISOR)) {
                is ResultadoApi.Exito -> _uiState.update { it.copy(usuarios = r.datos, cargando = false) }
                else -> _uiState.update { it.copy(cargando = false, error = r.mensajeUsuario) }
            }
        }
    }
}