package com.example.superpollo.ui.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.superpollo.ui.viewmodel.GalponesRemotosUiState

@Composable
fun GalponesRemotosScreen(
    state: GalponesRemotosUiState,
    onReintentar: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text(
            text = "Galpones del servidor",
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(16.dp))

        if (state.cargando) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
    }

        if (state.error != null) {
            Text(text = state.error, color = MaterialTheme.colorScheme.error)
            Button(onClick = onReintentar) { Text("Reintentar") }
        }

        if (state.galpones.isEmpty() && !state.cargando && state.error == null) {
            Text("Aún no hay galpones guardados")
        }

        LazyColumn {
            items(state.galpones, key = { it.idGalpon }) { galpon ->
                Card(modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = galpon.nomGalpon, style = MaterialTheme.typography.titleMedium)
                        Text(text = "Sector: ${galpon.idSector}")
                        Text(text = "Edad de las aves: ${galpon.edadAve} días")
                    }
                }
            }
        }
    }
}