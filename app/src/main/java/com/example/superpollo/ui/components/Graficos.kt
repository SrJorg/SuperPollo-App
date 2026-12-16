package com.example.superpollo.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

data class SegmentoDona(val valor: Int, val color: Color, val etiqueta: String)

data class SerieGrafico(val nombre: String, val color: Color, val puntos: List<Pair<Long, Double>>)
@Composable
fun GraficoDona(segmentos: List<SegmentoDona>, modifier: Modifier = Modifier.size(150.dp)) {
    val total = segmentos.sumOf { it.valor }
    val divisor = total.coerceAtLeast(1)
    val progreso = rememberAnimadoEntrada(1f, 900)
    val colorVacio = MaterialTheme.colorScheme.outline
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val grosor = size.minDimension * 0.18f
            val diametro = size.minDimension - grosor
            val origen = Offset(grosor / 2, grosor / 2)
            if (total == 0) {
                drawArc(colorVacio, 0f, 360f, false, origen, Size(diametro, diametro), style = Stroke(grosor))
            } else {
                var inicio = -90f
                segmentos.forEach { s ->
                    if (s.valor > 0) {
                        val barrido = 360f * s.valor / divisor * progreso
                        drawArc(
                            color = s.color, startAngle = inicio, sweepAngle = barrido, useCenter = false,
                            topLeft = origen, size = Size(diametro, diametro), style = Stroke(grosor)
                        )
                        inicio += barrido
                    }
                }
            }
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$total", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text("Total", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
fun LeyendaDona(segmentos: List<SegmentoDona>, modifier: Modifier = Modifier) {
    val total = segmentos.sumOf { it.valor }.coerceAtLeast(1)
    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        segmentos.forEach { s ->
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(10.dp).background(s.color, CircleShape))
                Spacer(Modifier.width(8.dp))
                Text(s.etiqueta, Modifier.weight(1f), style = MaterialTheme.typography.bodyMedium)
                Text(
                    "${s.valor} (${s.valor * 100 / total}%)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
@Composable
fun GraficoLineas(
    series: List<SerieGrafico>,
    modifier: Modifier = Modifier,
    minY: Double? = null,
    maxY: Double? = null
) {
    val progreso = rememberAnimadoEntrada(1f, 1000)
    val colorGrilla = MaterialTheme.colorScheme.outline
    Canvas(modifier.fillMaxWidth().height(160.dp)) {
        val todos = series.flatMap { it.puntos }
        if (todos.isEmpty()) return@Canvas
        val minX = todos.minOf { it.first }
        val maxX = todos.maxOf { it.first }.coerceAtLeast(minX + 1)
        val yMin = minY ?: (todos.minOf { it.second } - 2)
        val yMax = (maxY ?: (todos.maxOf { it.second } + 2)).coerceAtLeast(yMin + 1)

        repeat(4) { i ->
            val y = size.height * i / 3f
            drawLine(colorGrilla, Offset(0f, y), Offset(size.width, y), strokeWidth = 1f)
        }
        series.forEach { serie ->
            if (serie.puntos.size < 2) return@forEach
            val ruta = Path()
            serie.puntos.sortedBy { it.first }.forEachIndexed { i, (x, y) ->
                val px = ((x - minX).toFloat() / (maxX - minX)) * size.width
                val py = size.height - ((y - yMin) / (yMax - yMin)).toFloat() * size.height
                if (i == 0) ruta.moveTo(px, py) else ruta.lineTo(px, py)
            }
            clipRect(right = size.width * progreso) {
                drawPath(
                    ruta, serie.color,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
            }
        }
    }
}

@Composable
fun LeyendaSeries(series: List<SerieGrafico>, modifier: Modifier = Modifier) {
    androidx.compose.foundation.lazy.LazyRow(modifier, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
        items(series.size) { i ->
            val s = series[i]
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(8.dp).background(s.color, CircleShape))
                Spacer(Modifier.width(6.dp))
                Text(s.nombre, style = MaterialTheme.typography.labelSmall)
            }
        }
    }
}
@Composable
fun BarraComparativa(etiqueta: String, valorTexto: String, fraccion: Float, color: Color, modifier: Modifier = Modifier) {
    val animada = rememberAnimadoEntrada(fraccion.coerceIn(0f, 1f), 800)
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(etiqueta, Modifier.width(72.dp), style = MaterialTheme.typography.bodySmall)
        Box(
            Modifier
                .weight(1f)
                .height(10.dp)
                .background(MaterialTheme.colorScheme.outline.copy(alpha = 0.5f), RoundedCornerShape(50))
        ) {
            Box(
                Modifier
                    .fillMaxWidth(animada)
                    .height(10.dp)
                    .background(color, RoundedCornerShape(50))
            )
        }
        Text(
            valorTexto, Modifier.width(64.dp).padding(start = 8.dp),
            style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold
        )
    }
}
