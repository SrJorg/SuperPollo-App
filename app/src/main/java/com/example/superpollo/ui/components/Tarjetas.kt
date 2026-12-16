package com.example.superpollo.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.superpollo.data.model.Alerta
import com.example.superpollo.data.model.EstadoGalpon
import com.example.superpollo.ui.model.GalponResumen
import com.example.superpollo.ui.theme.VerdeOk
import com.example.superpollo.ui.theme.visual
import com.example.superpollo.util.formatoDecimal
import com.example.superpollo.util.tiempoRelativo
import androidx.compose.runtime.getValue

@Composable
fun EstadoBadge(estado: EstadoGalpon, modifier: Modifier = Modifier, pulsar: Boolean = false, texto: String? = null) {
    val v = estado.visual()
    val alfa = if (pulsar && estado == EstadoGalpon.CRITICO) rememberPulso() else 1f
    Surface(
        modifier = modifier.alpha(alfa),
        shape = RoundedCornerShape(50),
        color = v.color.copy(alpha = 0.16f)
    ) {
        Text(
            text = texto ?: v.etiqueta,
            color = v.color,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun IconoCircular(icono: ImageVector, color: Color, modifier: Modifier = Modifier, tamano: Int = 40) {
    Box(
        modifier = modifier
            .size(tamano.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(color.copy(alpha = 0.15f)),
        contentAlignment = Alignment.Center
    ) {
        Icon(icono, contentDescription = null, tint = color, modifier = Modifier.size((tamano * 0.55f).dp))
    }
}

/** Mosaico "Normales / Advertencia / Críticos / Revisión" con contador animado. */
@Composable
fun TarjetaEstado(
    valor: Int,
    etiqueta: String,
    estado: EstadoGalpon,
    modifier: Modifier = Modifier,
    porcentaje: Int? = null,
    onClick: (() -> Unit)? = null
) {
    val v = estado.visual()
    val colorFondo by animateColorAsState(v.fondo, tween(500), label = "fondoEstado")
    val animado = rememberAnimadoEntrada(valor.toFloat(), 700)
    Card(
        modifier = modifier.then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = colorFondo)
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(v.icono, contentDescription = null, tint = v.color, modifier = Modifier.size(32.dp))
            Spacer(Modifier.width(10.dp))
            Column {
                Text(
                    "${animado.toInt()}",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(etiqueta, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                if (porcentaje != null) {
                    Text("$porcentaje%", style = MaterialTheme.typography.labelSmall, color = v.color)
                }
            }
        }
    }
}

@Composable
fun GalponCard(resumen: GalponResumen, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) {
    val v = resumen.estado.visual()
    Card(
        modifier = modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clicConRebote(onClick) else Modifier),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            IconoCircular(v.icono, v.color, tamano = 44)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(resumen.nombre, style = MaterialTheme.typography.titleMedium)
                Text(
                    "Sector ${resumen.sector} · ${resumen.edadAve} días",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    "${formatoDecimal(resumen.temperatura)} °C · ${formatoDecimal(resumen.humedad)} %",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            EstadoBadge(resumen.estado, pulsar = true)
            Icon(
                Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
fun AlertaItem(alerta: Alerta, modifier: Modifier = Modifier, mostrarFecha: Boolean = true, onClick: () -> Unit) {
    val v = alerta.severidad.visual()
    val fondo = if (alerta.atendida) MaterialTheme.colorScheme.surface else v.fondo
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clicConRebote(onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = fondo),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            IconoCircular(
                if (alerta.atendida) Icons.Filled.CheckCircle else v.icono,
                if (alerta.atendida) VerdeOk else v.color,
                tamano = 40
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(alerta.nombreGalpon, style = MaterialTheme.typography.titleMedium)
                Text(alerta.titulo, style = MaterialTheme.typography.bodyMedium)
                Text(
                    "${alerta.detalle} · Sector ${alerta.sector}" +
                        if (mostrarFecha) " · ${tiempoRelativo(alerta.fechaHora)}" else "",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (alerta.atendida) EstadoBadge(EstadoGalpon.NORMAL, texto = "Atendida")
            else EstadoBadge(alerta.severidad, pulsar = true)
        }
    }
}

@Composable
fun SeccionTitulo(texto: String, modifier: Modifier = Modifier, accion: String? = null, onAccion: () -> Unit = {}) {
    Row(
        modifier = modifier
            .fillMaxWidth()
            .padding(top = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(texto, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        if (accion != null) {
            Text(
                accion,
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.labelLarge,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onAccion)
                    .padding(horizontal = 6.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
fun <T> FilaFiltros(
    opciones: List<T>,
    seleccionada: T,
    etiqueta: (T) -> String,
    onSeleccion: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    androidx.compose.foundation.lazy.LazyRow(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(opciones.size) { i ->
            val opcion = opciones[i]
            FilterChip(
                selected = opcion == seleccionada,
                onClick = { onSeleccion(opcion) },
                label = { Text(etiqueta(opcion)) },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = MaterialTheme.colorScheme.primary,
                    selectedLabelColor = Color.White
                )
            )
        }
    }
}

@Composable
fun EstadoVacio(icono: ImageVector, mensaje: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(icono, contentDescription = null, tint = VerdeOk, modifier = Modifier.size(48.dp))
        Spacer(Modifier.height(8.dp))
        Text(mensaje, color = MaterialTheme.colorScheme.onSurfaceVariant, style = MaterialTheme.typography.bodyMedium)
    }
}

/** Banner que entra y sale con animación (por ejemplo "2 galpones requieren atención"). */
@Composable
fun BannerAnimado(visible: Boolean, modifier: Modifier = Modifier, contenido: @Composable () -> Unit) {
    AnimatedVisibility(
        visible = visible,
        modifier = modifier,
        enter = fadeIn(tween(400)) + expandVertically(tween(400)),
        exit = fadeOut(tween(250)) + shrinkVertically(tween(250))
    ) { contenido() }
}
