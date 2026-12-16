package com.example.superpollo.ui.screen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Warehouse
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.superpollo.data.model.Accion
import com.example.superpollo.data.model.Galpon
import com.example.superpollo.ui.components.IconoCircular
import com.example.superpollo.ui.components.color
import com.example.superpollo.ui.components.icono
import com.example.superpollo.ui.theme.AzulOperario
import com.example.superpollo.ui.theme.TextoSuave
import com.example.superpollo.ui.theme.VerdeOk
import com.example.superpollo.util.formatoFechaHora
import kotlinx.coroutines.delay

@Composable
fun ConfirmacionScreen(accion: Accion?, galpon: Galpon?, onVolver: () -> Unit) {
    val escala = remember { Animatable(0f) }
    var detalleVisible by remember { mutableStateOf(false) }
    LaunchedEffect(Unit) {
        escala.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
        delay(100)
        detalleVisible = true
    }

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(32.dp))
        Icon(
            Icons.Filled.CheckCircle, contentDescription = null, tint = VerdeOk,
            modifier = Modifier.size(120.dp).scale(escala.value)
        )
        Spacer(Modifier.height(12.dp))
        Text("¡Acción registrada!", style = MaterialTheme.typography.headlineMedium)
        Spacer(Modifier.height(6.dp))
        Text(
            "La acción ha sido guardada correctamente y quedará disponible en el historial.",
            textAlign = TextAlign.Center,
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(24.dp))

        AnimatedVisibility(
            visible = detalleVisible && accion != null,
            enter = fadeIn(tween(400)) + slideInVertically(tween(400)) { it / 4 }
        ) {
            if (accion != null) {
                Card(
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                ) {
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        FilaDetalle(
                            { IconoCircular(Icons.Filled.Warehouse, AzulOperario) },
                            galpon?.nomGalpon ?: "Galpón ${accion.idGalpon}",
                            galpon?.let { "Sector ${it.idSector}" } ?: ""
                        )
                        FilaDetalle({ IconoCircular(accion.tipo.icono(), accion.tipo.color()) }, "Acción", accion.tipo.titulo)
                        if (accion.comentario.isNotBlank()) {
                            FilaDetalle({ IconoCircular(Icons.Filled.Edit, TextoSuave) }, "Comentario", accion.comentario)
                        }
                        FilaDetalle({ IconoCircular(Icons.Filled.Schedule, TextoSuave) }, "Fecha y hora", formatoFechaHora(accion.fechaHora))
                    }
                }
            }
        }

        Spacer(Modifier.height(28.dp))
        Button(
            onClick = onVolver,
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = RoundedCornerShape(14.dp)
        ) { Text("Volver al inicio") }
    }
}

@Composable
private fun FilaDetalle(icono: @Composable () -> Unit, titulo: String, valor: String) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        icono()
        Spacer(Modifier.width(12.dp))
        Column {
            Text(titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            if (valor.isNotBlank()) {
                Text(valor, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
