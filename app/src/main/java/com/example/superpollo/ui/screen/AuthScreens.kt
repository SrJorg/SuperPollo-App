package com.example.superpollo.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.superpollo.ui.components.BotonPrincipal
import com.example.superpollo.ui.components.Cabecera
import com.example.superpollo.ui.components.CampoValidado
import com.example.superpollo.ui.components.LogoSuperPollo
import com.example.superpollo.ui.components.MensajeError
import com.example.superpollo.ui.components.SelectorTurno
import com.example.superpollo.ui.components.aparecer
import com.example.superpollo.ui.components.sacudir
import com.example.superpollo.ui.theme.AzulPrimario
import com.example.superpollo.ui.viewmodel.LoginState
import com.example.superpollo.ui.viewmodel.RecuperarState
import com.example.superpollo.ui.viewmodel.RegistroState

@Composable
private fun Marca() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        LogoSuperPollo(tamano = 52.dp)
        Spacer(Modifier.width(12.dp))
        Column {
            Text("SuperPollo", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = AzulPrimario)
            Text(
                "Bienestar animal · Producción · Control",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun LoginScreen(
    state: LoginState,
    onCorreo: (String) -> Unit,
    onPassword: (String) -> Unit,
    onIngresar: () -> Unit,
    onRegistro: () -> Unit,
    onRecuperar: () -> Unit
) {
    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp)
            .aparecer(),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Marca()
        Spacer(Modifier.height(24.dp))
        Text("Hola, bienvenido", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Inicia sesión con tu correo de la empresa. Tu rol define lo que verás en la app.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(8.dp))
        Column(Modifier.sacudir(state.intentosFallidos), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            CampoValidado(
                state.correo, onCorreo, "Correo electrónico", Icons.Filled.Email, state.errorCorreo,
                placeholder = "nombre@agropollo.cl", teclado = KeyboardType.Email
            )
            CampoValidado(
                state.password, onPassword, "Contraseña", Icons.Filled.Lock, state.errorPassword,
                esPassword = true, imeAction = ImeAction.Done
            )
        }
        MensajeError(state.errorGeneral)
        BotonPrincipal("Iniciar sesión", state.cargando, onIngresar)
        TextButton(onClick = onRecuperar, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text("¿Olvidaste tu contraseña?")
        }
        TextButton(onClick = onRegistro, modifier = Modifier.align(Alignment.CenterHorizontally)) {
            Text("¿No tienes cuenta? Regístrate")
        }
    }
}

@Composable
fun RegistroScreen(
    state: RegistroState,
    turnos: List<String>,
    onNombre: (String) -> Unit,
    onCorreo: (String) -> Unit,
    onTelefono: (String) -> Unit,
    onTurno: (String) -> Unit,
    onPassword: (String) -> Unit,
    onConfirmacion: (String) -> Unit,
    onRegistrar: () -> Unit,
    onBack: () -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        Cabecera("Crear cuenta", subtitulo = "Las cuentas nuevas parten como Operario", onBack = onBack)
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(Modifier.sacudir(state.intentosFallidos), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                CampoValidado(state.nombre, onNombre, "Nombre completo", Icons.Filled.Person, state.errorNombre)
                CampoValidado(
                    state.correo, onCorreo, "Correo electrónico", Icons.Filled.Email, state.errorCorreo,
                    teclado = KeyboardType.Email
                )
                CampoValidado(
                    state.telefono, onTelefono, "Teléfono", Icons.Filled.Phone, state.errorTelefono,
                    placeholder = "+56 9 1234 5678", teclado = KeyboardType.Phone
                )
                SelectorTurno(turnos, state.turno, state.errorTurno, onTurno)
                CampoValidado(
                    state.password, onPassword, "Contraseña", Icons.Filled.Lock, state.errorPassword,
                    esPassword = true, contador = "Mínimo 8 caracteres, con letras y números"
                )
                CampoValidado(
                    state.confirmacion, onConfirmacion, "Repetir contraseña", Icons.Filled.Lock, state.errorConfirmacion,
                    esPassword = true, imeAction = ImeAction.Done
                )
            }
            MensajeError(state.errorGeneral)
        }
        BotonPrincipal("Crear cuenta", state.cargando, onRegistrar, Modifier.padding(16.dp))
    }
}

@Composable
fun RecuperarScreen(
    state: RecuperarState,
    onCorreo: (String) -> Unit,
    onCodigo: (String) -> Unit,
    onPassword: (String) -> Unit,
    onConfirmacion: (String) -> Unit,
    onSolicitar: () -> Unit,
    onRestablecer: () -> Unit,
    onCambiarCorreo: () -> Unit,
    onBack: () -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        Cabecera(
            "Recuperar contraseña",
            subtitulo = if (state.paso == 1) "Paso 1 de 2 · Te enviaremos un código" else "Paso 2 de 2 · Crea tu nueva contraseña",
            onBack = onBack
        )
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(Modifier.sacudir(state.intentosFallidos), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                if (state.paso == 1) {
                    Text(
                        "Ingresa el correo con el que te registraste.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    CampoValidado(
                        state.correo, onCorreo, "Correo electrónico", Icons.Filled.Email, state.errorCorreo,
                        teclado = KeyboardType.Email, imeAction = ImeAction.Done
                    )
                } else {
                    if (state.mensaje != null) {
                        Text(state.mensaje, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                    }
                    Text(state.correo, style = MaterialTheme.typography.titleMedium)
                    TextButton(onClick = onCambiarCorreo) { Text("Usar otro correo") }
                    CampoValidado(
                        state.codigo, onCodigo, "Código de 6 dígitos", Icons.Filled.Pin, state.errorCodigo,
                        teclado = KeyboardType.NumberPassword
                    )
                    CampoValidado(
                        state.password, onPassword, "Nueva contraseña", Icons.Filled.Lock, state.errorPassword,
                        esPassword = true, contador = "Mínimo 8 caracteres, con letras y números"
                    )
                    CampoValidado(
                        state.confirmacion, onConfirmacion, "Repetir contraseña", Icons.Filled.Lock, state.errorConfirmacion,
                        esPassword = true, imeAction = ImeAction.Done
                    )
                }
            }
            MensajeError(state.errorGeneral)
        }
        BotonPrincipal(
            if (state.paso == 1) "Enviar código" else "Cambiar contraseña",
            state.cargando,
            if (state.paso == 1) onSolicitar else onRestablecer,
            Modifier.padding(16.dp)
        )
    }
}
