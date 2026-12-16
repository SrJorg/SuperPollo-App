package com.example.superpollo.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.superpollo.data.UmbralesData
import com.example.superpollo.data.model.Alerta
import com.example.superpollo.data.model.EstadoGalpon
import com.example.superpollo.data.repository.SuperPolloRepository
import com.example.superpollo.domain.Reglas
import com.example.superpollo.domain.validation.Validadores
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MedicionFormState(
    val temperatura: String = "",
    val humedad: String = "",
    val errorTemperatura: String? = null,
    val errorHumedad: String? = null,
    val guardando: Boolean = false,
    val intentosFallidos: Int = 0,
    val errorGuardado: String? = null
)

data class ResultadoMedicion(
    val nombreGalpon: String,
    val estado: EstadoGalpon,
    val temperatura: Double,
    val humedad: Double,
    val alertas: List<Alerta> = emptyList()
)

/** Formulario "Registrar medición manual" (por si un sensor falla o para verificar en terreno). */
class MedicionFormViewModel(private val repo: SuperPolloRepository) : ViewModel() {

    private val _state = MutableStateFlow(MedicionFormState())
    val state: StateFlow<MedicionFormState> = _state.asStateFlow()

    fun onTemperaturaChange(texto: String) = _state.update {
        it.copy(temperatura = texto, errorTemperatura = Validadores.temperatura(texto))
    }

    fun onHumedadChange(texto: String) = _state.update {
        it.copy(humedad = texto, errorHumedad = Validadores.humedad(texto))
    }

    fun guardar(idGalpon: Int, onExito: (ResultadoMedicion) -> Unit) {
        val s = _state.value
        if (s.guardando) return
        val eTemp = Validadores.temperatura(s.temperatura)
        val eHum = Validadores.humedad(s.humedad)
        if (eTemp != null || eHum != null) {
            _state.update {
                it.copy(errorTemperatura = eTemp, errorHumedad = eHum, intentosFallidos = it.intentosFallidos + 1)
            }
            return
        }
        val temp = Validadores.parsearDecimal(s.temperatura) ?: return
        val hum = Validadores.parsearDecimal(s.humedad) ?: return
        _state.update { it.copy(guardando = true, errorGuardado = null) }
        viewModelScope.launch {
            try {
                val galpon = repo.obtenerGalpon(idGalpon)
                if (galpon == null) {
                    _state.update { it.copy(errorGuardado = "El galpón ya no existe.") }
                    return@launch
                }
                val medicion = repo.agregarMedicion(idGalpon, temp, hum)
                val estado = UmbralesData.peor(
                    UmbralesData.evaluar(galpon.edadAve, temp),
                    UmbralesData.evaluarHumedad(hum)
                )
                val alertas = Reglas.generarAlertas(
                    Reglas.armarResumenes(listOf(galpon), listOf(medicion)),
                    emptyMap()
                )
                onExito(ResultadoMedicion(galpon.nomGalpon, estado, temp, hum, alertas))
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _state.update { it.copy(errorGuardado = "No se pudo guardar la medición. Inténtalo de nuevo.") }
            } finally {
                _state.update { it.copy(guardando = false) }
            }
        }
    }
}
