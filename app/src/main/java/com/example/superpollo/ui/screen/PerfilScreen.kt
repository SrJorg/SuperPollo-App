package com.example.superpollo.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.superpollo.ui.components.Cabecera
import com.example.superpollo.ui.components.CampoValidado
import com.example.superpollo.ui.components.sacudir
import com.example.superpollo.ui.viewmodel.PerfilFormState

@Composable
fun PerfilScreen(
    state: PerfilFormState,
    turnos: List<String>,
    onNombre: (String) -> Unit,
    onCorreo: (String) -> Unit,
    onTelefono: (String) -> Unit,
    onTurno: (String) -> Unit,
    onGuardar: () -> Unit,
    onBack: () -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        Cabecera("Mi perfil", subtitulo = "Estos datos firman las acciones que registras", onBack = onBack)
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
                Text("Turno", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    turnos.forEach { t ->
                        FilterChip(selected = state.turno == t, onClick = { onTurno(t) }, label = { Text(t) })
                    }
                }
                if (state.errorTurno != null) {
                    Text(state.errorTurno, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        if (state.errorGuardado != null) {
            Text(
                state.errorGuardado,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
        Button(
            onClick = onGuardar,
            enabled = !state.guardando,
            modifier = Modifier.fillMaxWidth().padding(16.dp).height(52.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            if (state.guardando) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
            else Text("Guardar perfil")
        }
    }
}
