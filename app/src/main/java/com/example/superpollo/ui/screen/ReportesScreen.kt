package com.example.superpollo.ui.screen

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.superpollo.data.model.Alerta
import com.example.superpollo.data.model.Galpon
import com.example.superpollo.data.model.Medicion
import com.example.superpollo.data.model.TipoAlerta
import com.example.superpollo.domain.Reglas
import com.example.superpollo.ui.components.BarraComparativa
import com.example.superpollo.ui.components.Cabecera
import com.example.superpollo.ui.components.GraficoDona
import com.example.superpollo.ui.components.IconoCircular
import com.example.superpollo.ui.components.LeyendaDona
import com.example.superpollo.ui.components.SegmentoDona
import com.example.superpollo.ui.components.SeccionTitulo
import com.example.superpollo.ui.components.aparecer
import com.example.superpollo.ui.theme.AmbarAdvertencia
import com.example.superpollo.ui.theme.RojoCritico
import com.example.superpollo.ui.theme.AzulOperario
import com.example.superpollo.util.duracionLegible

@Composable
fun ReportesScreen(
    galpones: List<Galpon>,
    mediciones: List<Medicion>,
    alertas: List<Alerta>,
    onBack: () -> Unit
) {
    val porTipo = Reglas.incidenciasPorTipo(galpones, mediciones)
    val segmentos = listOf(
        SegmentoDona(porTipo[TipoAlerta.TEMPERATURA] ?: 0, RojoCritico, "Temperatura"),
        SegmentoDona(porTipo[TipoAlerta.HUMEDAD] ?: 0, AmbarAdvertencia, "Humedad")
    )
    val porGalpon = Reglas.incidenciasPorGalpon(galpones, mediciones).take(3)
    val maximo = (porGalpon.maxOfOrNull { it.second } ?: 1).coerceAtLeast(1)
    val tiempo = Reglas.tiempoMedioResolucion(alertas)

    Column(Modifier.fillMaxSize()) {
        Cabecera("Reportes", subtitulo = "Resumen de las últimas 24 horas", onBack = onBack)
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SeccionTitulo("Incidencias por tipo")
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    GraficoDona(segmentos, Modifier.size(140.dp))
                    Spacer(Modifier.width(16.dp))
                    LeyendaDona(segmentos, Modifier.weight(1f))
                }
            }

            SeccionTitulo("Tiempo medio de resolución")
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    IconoCircular(Icons.Filled.Timer, AzulOperario, tamano = 48)
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(
                            tiempo?.let { duracionLegible(it) } ?: "—",
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Text(
                            if (tiempo == null) "Aún no hay alertas atendidas" else "Desde la alerta hasta la acción registrada",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            SeccionTitulo("Galpones con más incidencias")
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    porGalpon.forEach { (g, n) ->
                        BarraComparativa(g.nomGalpon, "$n", n.toFloat() / maximo, RojoCritico)
                    }
                }
                Column(
                    Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 16.dp)
                        .aparecer(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) { }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}
