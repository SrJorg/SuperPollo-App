package com.example.superpollo.ui.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.superpollo.data.model.EstadoGalpon
import com.example.superpollo.ui.model.GalponResumen


@Composable
fun GalponCard(resumen: GalponResumen) {

    val colorEstado = when (resumen.estado) {
        EstadoGalpon.NORMAL -> Color(0xFF4CAF50)
        EstadoGalpon.ADVERTENCIA -> Color(0xFFFFC107)
        EstadoGalpon.CRITICO -> Color(0xFFF44336)
        EstadoGalpon.REVISAR -> Color(0xFF9E9E9E)
    }

    val textoEstado = when (resumen.estado) {
        EstadoGalpon.NORMAL -> "Estado normal"
        EstadoGalpon.ADVERTENCIA -> "Advertencia"
        EstadoGalpon.CRITICO -> "¡Estado crítico!"
        EstadoGalpon.REVISAR -> "Requiere revisión"
    }

    Card(
        colors = CardDefaults.cardColors(
            containerColor = colorEstado.copy(alpha = 0.15f)
        ),
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text(
                text = resumen.nombre,
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = "Sector ${resumen.sector} · ${resumen.edadAve} días"
            )

            Text(
                text = "${resumen.temperatura} °C · ${resumen.humedad} %"
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = textoEstado,
                color = colorEstado,
                style = MaterialTheme.typography.titleSmall
            )
        }
    }
}




