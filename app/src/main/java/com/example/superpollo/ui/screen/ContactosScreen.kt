package com.example.superpollo.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.superpollo.ui.viewmodel.ContactosUiState
import androidx.compose.foundation.lazy.items

@Composable
fun ContactosScreen(
    state: ContactosUiState,
    onReintentar: () -> Unit,
    onBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        TextButton(onClick = onBack) { Text("Volver") }
        Text(
            text = "Supervisores responsables",
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(16.dp))

        when {
            state.cargando -> CircularProgressIndicator()

            state.error != null -> {
                Text(text = state.error, color = MaterialTheme.colorScheme.error)
                Button(onClick = onReintentar) { Text("Reintentar") }
            }

            else -> LazyColumn {
                items(state.usuarios) { usuario ->
                    Card (modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = usuario.nombre, style = MaterialTheme.typography.titleMedium)
                            Text(text = "Teléfono: ${usuario.telefono}")
                            Text(text = "Correo: ${usuario.correo}")
                            Text(text = "Turno: ${usuario.turno}")
                        }
                    }
                }
            }
        }
    }
}