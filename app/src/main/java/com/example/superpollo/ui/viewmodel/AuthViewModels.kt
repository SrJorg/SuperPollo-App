package com.example.superpollo.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.superpollo.data.model.RegistroRequest
import com.example.superpollo.data.remote.ResultadoApi
import com.example.superpollo.data.repository.AuthRepository
import com.example.superpollo.domain.validation.Validadores
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** Errores por campo que devolvió el servidor (vacío si no hubo). */
internal fun ResultadoApi<*>.erroresDeCampo(): Map<String, String> =
    (this as? ResultadoApi.ErrorServidor)?.errores.orEmpty()

data class LoginState(
    val correo: String = "",
    val password: String = "",
    val errorCorreo: String? = null,
    val errorPassword: String? = null,
    val cargando: Boolean = false,
    val errorGeneral: String? = null,
    val intentosFallidos: Int = 0
)

class LoginViewModel(private val auth: AuthRepository) : ViewModel() {

    private val _state = MutableStateFlow(LoginState())
    val state: StateFlow<LoginState> = _state.asStateFlow()

    fun onCorreoChange(v: String) = _state.update { it.copy(correo = v, errorCorreo = Validadores.correo(v), errorGeneral = null) }
    fun onPasswordChange(v: String) =
        _state.update { it.copy(password = v, errorPassword = Validadores.passwordObligatoria(v), errorGeneral = null) }

    /** La sesión queda guardada en DataStore; la navegación reacciona sola al cambio de sesión. */
    fun iniciarSesion() {
        val s = _state.value
        if (s.cargando) return
        val eC = Validadores.correo(s.correo)
        val eP = Validadores.passwordObligatoria(s.password)
        if (eC != null || eP != null) {
            _state.update { it.copy(errorCorreo = eC, errorPassword = eP, intentosFallidos = it.intentosFallidos + 1) }
            return
        }
        _state.update { it.copy(cargando = true, errorGeneral = null) }
        viewModelScope.launch {
            val r = auth.login(s.correo.trim(), s.password)
            _state.update {
                if (r is ResultadoApi.Exito) it.copy(cargando = false, password = "")
                else it.copy(
                    cargando = false,
                    errorGeneral = r.mensajeUsuario,
                    errorCorreo = r.erroresDeCampo()["correo"] ?: it.errorCorreo,
                    errorPassword = r.erroresDeCampo()["password"] ?: it.errorPassword,
                    intentosFallidos = it.intentosFallidos + 1
                )
            }
        }
    }
}

data class RegistroState(
    val nombre: String = "",
    val correo: String = "",
    val telefono: String = "",
    val turno: String = "",
    val password: String = "",
    val confirmacion: String = "",
    val errorNombre: String? = null,
    val errorCorreo: String? = null,
    val errorTelefono: String? = null,
    val errorTurno: String? = null,
    val errorPassword: String? = null,
    val errorConfirmacion: String? = null,
    val cargando: Boolean = false,
    val errorGeneral: String? = null,
    val intentosFallidos: Int = 0
)

class RegistroViewModel(private val auth: AuthRepository) : ViewModel() {

    val turnos = listOf("Mañana", "Tarde", "Noche")

    private val _state = MutableStateFlow(RegistroState())
    val state: StateFlow<RegistroState> = _state.asStateFlow()

    fun onNombreChange(v: String) = _state.update { it.copy(nombre = v, errorNombre = Validadores.nombre(v)) }
    fun onCorreoChange(v: String) = _state.update { it.copy(correo = v, errorCorreo = Validadores.correo(v)) }
    fun onTelefonoChange(v: String) = _state.update { it.copy(telefono = v, errorTelefono = Validadores.telefono(v)) }
    fun onTurnoChange(v: String) = _state.update { it.copy(turno = v, errorTurno = Validadores.turno(v)) }
    fun onPasswordChange(v: String) = _state.update {
        it.copy(
            password = v,
            errorPassword = Validadores.password(v),
            errorConfirmacion = if (it.confirmacion.isEmpty()) null else Validadores.confirmacion(v, it.confirmacion)
        )
    }
    fun onConfirmacionChange(v: String) =
        _state.update { it.copy(confirmacion = v, errorConfirmacion = Validadores.confirmacion(it.password, v)) }

    fun registrar() {
        val s = _state.value
        if (s.cargando) return
        val errores = RegistroState(
            errorNombre = Validadores.nombre(s.nombre),
            errorCorreo = Validadores.correo(s.correo),
            errorTelefono = Validadores.telefono(s.telefono),
            errorTurno = Validadores.turno(s.turno),
            errorPassword = Validadores.password(s.password),
            errorConfirmacion = Validadores.confirmacion(s.password, s.confirmacion)
        )
        val hayError = listOf(
            errores.errorNombre, errores.errorCorreo, errores.errorTelefono,
            errores.errorTurno, errores.errorPassword, errores.errorConfirmacion
        ).any { it != null }
        if (hayError) {
            _state.update {
                it.copy(
                    errorNombre = errores.errorNombre, errorCorreo = errores.errorCorreo,
                    errorTelefono = errores.errorTelefono, errorTurno = errores.errorTurno,
                    errorPassword = errores.errorPassword, errorConfirmacion = errores.errorConfirmacion,
                    intentosFallidos = it.intentosFallidos + 1
                )
            }
            return
        }
        _state.update { it.copy(cargando = true, errorGeneral = null) }
        viewModelScope.launch {
            val r = auth.registrar(
                RegistroRequest(s.nombre.trim(), s.correo.trim(), s.telefono.trim(), s.turno, s.password)
            )
            val campos = r.erroresDeCampo()
            _state.update {
                if (r is ResultadoApi.Exito) it.copy(cargando = false)
                else it.copy(
                    cargando = false,
                    errorGeneral = r.mensajeUsuario,
                    errorNombre = campos["nombre"] ?: it.errorNombre,
                    errorCorreo = campos["correo"] ?: it.errorCorreo,
                    errorTelefono = campos["telefono"] ?: it.errorTelefono,
                    errorTurno = campos["turno"] ?: it.errorTurno,
                    errorPassword = campos["password"] ?: it.errorPassword,
                    intentosFallidos = it.intentosFallidos + 1
                )
            }
        }
    }
}

/** Paso 1: pedir el código por correo. Paso 2: ingresar código y nueva contraseña. */
data class RecuperarState(
    val paso: Int = 1,
    val correo: String = "",
    val codigo: String = "",
    val password: String = "",
    val confirmacion: String = "",
    val errorCorreo: String? = null,
    val errorCodigo: String? = null,
    val errorPassword: String? = null,
    val errorConfirmacion: String? = null,
    val cargando: Boolean = false,
    val mensaje: String? = null,
    val errorGeneral: String? = null,
    val intentosFallidos: Int = 0
)

class RecuperarViewModel(private val auth: AuthRepository) : ViewModel() {

    private val _state = MutableStateFlow(RecuperarState())
    val state: StateFlow<RecuperarState> = _state.asStateFlow()

    fun onCorreoChange(v: String) = _state.update { it.copy(correo = v, errorCorreo = Validadores.correo(v)) }
    fun onCodigoChange(v: String) =
        _state.update { it.copy(codigo = v.filter(Char::isDigit).take(6), errorCodigo = Validadores.codigo(v)) }
    fun onPasswordChange(v: String) = _state.update { it.copy(password = v, errorPassword = Validadores.password(v)) }
    fun onConfirmacionChange(v: String) =
        _state.update { it.copy(confirmacion = v, errorConfirmacion = Validadores.confirmacion(it.password, v)) }

    fun volverAlPaso1() = _state.update { it.copy(paso = 1, mensaje = null, errorGeneral = null) }

    fun solicitarCodigo() {
        val s = _state.value
        if (s.cargando) return
        val eC = Validadores.correo(s.correo)
        if (eC != null) {
            _state.update { it.copy(errorCorreo = eC, intentosFallidos = it.intentosFallidos + 1) }
            return
        }
        _state.update { it.copy(cargando = true, errorGeneral = null) }
        viewModelScope.launch {
            val r = auth.solicitarCodigo(s.correo.trim())
            _state.update {
                if (r is ResultadoApi.Exito) it.copy(
                    cargando = false, paso = 2,
                    mensaje = "Si el correo está registrado, te enviamos un código de 6 dígitos. Vence en 10 minutos."
                )
                else it.copy(cargando = false, errorGeneral = r.mensajeUsuario, intentosFallidos = it.intentosFallidos + 1)
            }
        }
    }

    fun restablecer(onExito: () -> Unit) {
        val s = _state.value
        if (s.cargando) return
        val eCod = Validadores.codigo(s.codigo)
        val eP = Validadores.password(s.password)
        val eConf = Validadores.confirmacion(s.password, s.confirmacion)
        if (eCod != null || eP != null || eConf != null) {
            _state.update {
                it.copy(errorCodigo = eCod, errorPassword = eP, errorConfirmacion = eConf, intentosFallidos = it.intentosFallidos + 1)
            }
            return
        }
        _state.update { it.copy(cargando = true, errorGeneral = null) }
        viewModelScope.launch {
            val r = auth.restablecer(s.correo.trim(), s.codigo, s.password)
            if (r is ResultadoApi.Exito) {
                _state.update { it.copy(cargando = false) }
                onExito()
            } else {
                val campos = r.erroresDeCampo()
                _state.update {
                    it.copy(
                        cargando = false,
                        errorGeneral = r.mensajeUsuario,
                        errorCodigo = campos["codigo"] ?: it.errorCodigo,
                        errorPassword = campos["nuevaPassword"] ?: it.errorPassword,
                        intentosFallidos = it.intentosFallidos + 1
                    )
                }
            }
        }
    }
}
