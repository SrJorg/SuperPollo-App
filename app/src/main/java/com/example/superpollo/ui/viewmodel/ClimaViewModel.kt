package com.example.superpollo.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.superpollo.data.model.Clima
import com.example.superpollo.data.remote.ResultadoApi
import com.example.superpollo.data.repository.ClimaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class ClimaUiState(
    val clima: Clima? = null,
    val cargando: Boolean = false,
    val error: String? = null
)

class ClimaViewModel(private val repo: ClimaRepository) : ViewModel() {

    private val _state = MutableStateFlow(ClimaUiState())
    val state: StateFlow<ClimaUiState> = _state.asStateFlow()

    fun cargar() {
        if (_state.value.cargando) return
        _state.value = _state.value.copy(cargando = true, error = null)
        viewModelScope.launch {
            _state.value = when (val r = repo.obtener()) {
                is ResultadoApi.Exito -> ClimaUiState(clima = r.datos)
                ResultadoApi.SinConexion -> _state.value.copy(cargando = false, error = "Sin internet: no se pudo consultar el clima.")
                is ResultadoApi.ErrorServidor -> _state.value.copy(cargando = false, error = "No se pudo consultar el clima (${r.mensaje}).")
            }
        }
    }
}
