package com.example.superpollo.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.superpollo.data.model.Galpon
import com.example.superpollo.data.repository.GalponesRemoteRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class GalponesRemotosUiState(
    val galpones: List<Galpon> = emptyList(),
    val cargando: Boolean = false,
    val error: String? = null
)

class GalponesRemotosViewModel(
    private val repository: GalponesRemoteRepository
) : ViewModel() {

    private val _cargando = MutableStateFlow(false)
    private val _error = MutableStateFlow<String?>(null)

    val uiState: StateFlow<GalponesRemotosUiState> =
        combine(repository.galpones, _cargando, _error) { lista, cargando, error ->
            GalponesRemotosUiState(galpones = lista, cargando = cargando, error = error)
        }.stateIn(
            viewModelScope, SharingStarted.Eagerly, GalponesRemotosUiState())

    fun actualizar() {
        viewModelScope.launch {
            _cargando.value = true
            _error.value = null
            // Si falla se muestra el motivo (sin conexión o error del servidor).
            _error.value = repository.sincronizar().mensajeUsuario
            _cargando.value = false
        }
    }
}