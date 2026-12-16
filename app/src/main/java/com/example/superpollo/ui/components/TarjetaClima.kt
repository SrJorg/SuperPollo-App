package com.example.superpollo.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.CloudOff
import androidx.compose.material.icons.filled.Thunderstorm
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.superpollo.ui.theme.AmbarAdvertencia
import com.example.superpollo.ui.theme.AzulClaro
import com.example.superpollo.ui.theme.AzulPrimario
import com.example.superpollo.ui.theme.TextoSuave
import com.example.superpollo.ui.viewmodel.ClimaUiState
import com.example.superpollo.util.formatoDecimal

private fun iconoClima(codigo: Int): ImageVector = when (codigo) {
    0, 1 -> Icons.Filled.WbSunny
    in 95..99 -> Icons.Filled.Thunderstorm
    in 51..67, in 80..82 -> Icons.Filled.WaterDrop
    else -> Icons.Filled.Cloud
}

/** Clima exterior de la granja (API pública Open-Meteo). */
@Composable
fun TarjetaClima(state: ClimaUiState, onReintentar: () -> Unit, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = AzulClaro)
    ) {
        val clima = state.clima
        when {
            clima != null -> Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(iconoClima(clima.codigo), contentDescription = null, tint = AzulPrimario, modifier = Modifier.size(36.dp))
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Clima exterior · ${clima.lugar}", style = MaterialTheme.typography.bodySmall, color = TextoSuave)
                        Text(
                            "${formatoDecimal(clima.temperatura)} °C · ${clima.descripcion}",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    Dato(Icons.Filled.WaterDrop, "Humedad ${formatoDecimal(clima.humedad)} %")
                    Dato(Icons.Filled.Air, "Viento ${formatoDecimal(clima.viento)} km/h")
                }
                if (clima.consejo != null) {
                    Text(clima.consejo, style = MaterialTheme.typography.bodySmall, color = AmbarAdvertencia, fontWeight = FontWeight.SemiBold)
                }
            }
            state.cargando -> Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                Spacer(Modifier.width(12.dp))
                Text("Consultando el clima exterior…", style = MaterialTheme.typography.bodyMedium)
            }
            else -> Row(Modifier.padding(start = 14.dp, end = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.CloudOff, contentDescription = null, tint = TextoSuave)
                Spacer(Modifier.width(12.dp))
                Text(
                    state.error ?: "Clima no disponible",
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.weight(1f).padding(vertical = 14.dp)
                )
                TextButton(onClick = onReintentar) { Text("Reintentar") }
            }
        }
    }
}

@Composable
private fun Dato(icono: ImageVector, texto: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icono, contentDescription = null, tint = TextoSuave, modifier = Modifier.size(16.dp))
        Spacer(Modifier.width(4.dp))
        Text(texto, style = MaterialTheme.typography.bodySmall)
    }
}
