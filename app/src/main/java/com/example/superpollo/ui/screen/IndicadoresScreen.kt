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
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.superpollo.data.model.Galpon
import com.example.superpollo.data.model.Medicion
import com.example.superpollo.domain.Indicadores
import com.example.superpollo.domain.Metrica
import com.example.superpollo.domain.Reglas
import com.example.superpollo.ui.components.BarraComparativa
import com.example.superpollo.ui.components.Cabecera
import com.example.superpollo.ui.components.FilaFiltros
import com.example.superpollo.ui.components.GraficoDona
import com.example.superpollo.ui.components.GraficoLineas
import com.example.superpollo.ui.components.IconoCircular
import com.example.superpollo.ui.components.LeyendaDona
import com.example.superpollo.ui.components.LeyendaSeries
import com.example.superpollo.ui.components.SegmentoDona
import com.example.superpollo.ui.components.SerieGrafico
import com.example.superpollo.ui.components.SeccionTitulo
import com.example.superpollo.ui.components.TarjetaEstado
import com.example.superpollo.data.model.EstadoGalpon
import com.example.superpollo.ui.components.rememberAnimadoEntrada
import com.example.superpollo.ui.model.GalponResumen
import com.example.superpollo.ui.theme.AmbarAdvertencia
import com.example.superpollo.ui.theme.RojoCritico
import com.example.superpollo.ui.theme.SeriesColores
import com.example.superpollo.ui.theme.VerdeOk
import com.example.superpollo.ui.theme.visual
import com.example.superpollo.util.formatoDecimal

@Composable
fun IndicadoresScreen(
    indicadores: Indicadores,
    resumenes: List<GalponResumen>,
    galpones: List<Galpon>,
    mediciones: List<Medicion>
) {
    var metrica by rememberSaveable { mutableStateOf(Metrica.TEMPERATURA) }
    val series = galpones.mapIndexed { i, g ->
        SerieGrafico(
            "Sector ${g.idSector}",
            SeriesColores[i % SeriesColores.size],
            Reglas.serie(g.idGalpon, mediciones, metrica).map { it.tiempo to it.valor }
        )
    }
    val progresoCumplimiento = rememberAnimadoEntrada(indicadores.cumplimiento / 100f, 900)
    val unidad = if (metrica == Metrica.TEMPERATURA) "°C" else "%"

    Column(Modifier.fillMaxSize()) {
        Cabecera("Indicadores operacionales", subtitulo = "Últimas 24 horas")
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TarjetaEstado(indicadores.total, "Galpones totales", EstadoGalpon.REVISAR, Modifier.weight(1f))
                TarjetaEstado(indicadores.criticos, "Con alertas críticas", EstadoGalpon.CRITICO, Modifier.weight(1f))
                TarjetaEstado(indicadores.normales, "Estado normal", EstadoGalpon.NORMAL, Modifier.weight(1f))
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconoCircular(Icons.Filled.Insights, MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("${indicadores.cumplimiento}%", style = MaterialTheme.typography.headlineMedium)
                            Text(
                                "Cumplimiento de rangos objetivo",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    LinearProgressIndicator(
                        progress = { progresoCumplimiento },
                        modifier = Modifier.fillMaxWidth().height(8.dp),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surface
                    )
                }
            }

            SeccionTitulo("Distribución por estado")
            val segmentos = listOf(
                SegmentoDona(indicadores.normales, VerdeOk, "Normal"),
                SegmentoDona(indicadores.advertencia, AmbarAdvertencia, "Advertencia"),
                SegmentoDona(indicadores.criticos, RojoCritico, "Crítico")
            )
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

            SeccionTitulo("Tendencias por sector")
            FilaFiltros(
                opciones = Metrica.entries,
                seleccionada = metrica,
                etiqueta = { if (it == Metrica.TEMPERATURA) "Temperatura" else "Humedad" },
                onSeleccion = { metrica = it }
            )
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "${if (metrica == Metrica.TEMPERATURA) "Temperatura" else "Humedad"} por sector ($unidad)",
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    LeyendaSeries(series)
                    GraficoLineas(series)
                }
            }

            SeccionTitulo("Comparativa por sector")
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    resumenes.sortedBy { it.sector }.forEach { r ->
                        val valor = if (metrica == Metrica.TEMPERATURA) r.temperatura else r.humedad
                        val maximo = if (metrica == Metrica.TEMPERATURA) 45f else 100f
                        val estado = if (metrica == Metrica.TEMPERATURA) r.estadoTemperatura else r.estadoHumedad
                        BarraComparativa(
                            "Sector ${r.sector}", "${formatoDecimal(valor)} $unidad",
                            valor.toFloat() / maximo, estado.visual().color
                        )
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}
