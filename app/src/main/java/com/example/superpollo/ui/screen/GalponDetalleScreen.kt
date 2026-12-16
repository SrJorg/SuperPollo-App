package com.example.superpollo.ui.screen

import android.content.ActivityNotFoundException
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.Warehouse
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import coil.request.ImageRequest
import com.example.superpollo.data.UmbralesData
import com.example.superpollo.data.model.EstadoGalpon
import com.example.superpollo.data.model.Medicion
import com.example.superpollo.data.model.Rol
import com.example.superpollo.domain.PerfilRol
import com.example.superpollo.nativo.Camara
import com.example.superpollo.ui.components.Cabecera
import com.example.superpollo.ui.components.EstadoBadge
import com.example.superpollo.ui.components.GraficoLineas
import com.example.superpollo.ui.components.IconoCircular
import com.example.superpollo.ui.components.LeyendaSeries
import com.example.superpollo.ui.components.SerieGrafico
import com.example.superpollo.ui.components.SeccionTitulo
import com.example.superpollo.ui.model.GalponResumen
import com.example.superpollo.ui.theme.AzulOperario
import com.example.superpollo.ui.theme.RojoCritico
import com.example.superpollo.ui.theme.VerdeOk
import com.example.superpollo.ui.theme.visual
import com.example.superpollo.util.formatoDecimal
import com.example.superpollo.util.formatoHora
import java.io.File

@Composable
fun GalponDetalleScreen(
    resumen: GalponResumen?,
    mediciones: List<Medicion>,
    rutaFoto: String?,
    rol: Rol?,
    onBack: () -> Unit,
    onRegistrarAccion: () -> Unit,
    onRegistrarMedicion: () -> Unit,
    onHistorial: () -> Unit,
    onFotoTomada: (String) -> Unit,
    mostrarMensaje: (String) -> Unit
) {
    if (resumen == null) {
        Column(Modifier.fillMaxSize()) {
            Cabecera("Galpón", onBack = onBack)
            Text("Cargando datos del galpón…", Modifier.padding(24.dp))
        }
        return
    }

    val context = LocalContext.current
    val v = resumen.estado.visual()
    val umbral = UmbralesData.buscarPorEdad(resumen.edadAve)
    // Operario y Supervisor registran; Jefatura y Administrador solo consultan.
    val puedeRegistrar = rol?.let { PerfilRol.de(it).puedeRegistrar } ?: false

    // Cámara: la foto se guarda con FileProvider.
    var archivoPendiente by rememberSaveable { mutableStateOf<String?>(null) }
    val camara = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { exito ->
        val ruta = archivoPendiente
        archivoPendiente = null
        if (exito && ruta != null) {
            onFotoTomada(ruta)
            mostrarMensaje("Foto del galpón guardada")
        } else if (ruta != null) {
            File(ruta).delete()
        }
    }
    fun tomarFoto() {
        val archivo = Camara.crearArchivoFoto(context, resumen.idGalpon)
        archivoPendiente = archivo.absolutePath
        try {
            camara.launch(Camara.uriSegura(context, archivo))
        } catch (e: ActivityNotFoundException) {
            archivoPendiente = null
            mostrarMensaje("No hay una aplicación de cámara disponible")
        }
    }

    Column(Modifier.fillMaxSize()) {
        Cabecera(resumen.nombre, onBack = onBack) {
            EstadoBadge(resumen.estado, pulsar = true)
            Spacer(Modifier.width(12.dp))
        }
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Foto del galpón
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer)
            ) {
                AnimatedContent(
                    targetState = rutaFoto?.takeIf { File(it).exists() },
                    transitionSpec = { fadeIn(tween(500)) togetherWith fadeOut(tween(300)) },
                    label = "foto"
                ) { ruta ->
                    if (ruta != null) {
                        AsyncImage(
                            model = ImageRequest.Builder(context).data(File(ruta)).crossfade(true).build(),
                            contentDescription = "Foto de ${resumen.nombre}",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Column(
                            Modifier.fillMaxSize(),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(Icons.Filled.Warehouse, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(48.dp))
                            Text("Sin foto del galpón", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }
                FilledIconButton(
                    onClick = { tomarFoto() },
                    modifier = Modifier.align(Alignment.BottomEnd).padding(10.dp)
                ) {
                    Icon(Icons.Filled.PhotoCamera, contentDescription = "Tomar foto del galpón")
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                IconoCircular(Icons.Filled.Warehouse, AzulOperario, tamano = 48)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text(resumen.nombre, style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Sector ${resumen.sector} · ${resumen.edadAve} días (edad de aves)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                TarjetaMedida(
                    "Temperatura", "${formatoDecimal(resumen.temperatura)} °C",
                    Icons.Filled.Thermostat, resumen.estadoTemperatura, Modifier.weight(1f)
                )
                TarjetaMedida(
                    "Humedad", "${formatoDecimal(resumen.humedad)} %",
                    Icons.Filled.WaterDrop, resumen.estadoHumedad, Modifier.weight(1f)
                )
            }

            SeccionTitulo("Rangos recomendados (${resumen.edadAve} días)")
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Row(Modifier.padding(14.dp).fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Temperatura", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            umbral?.let { "${formatoDecimal(it.advertenciaMinima)} – ${formatoDecimal(it.advertenciaMaxima)} °C" } ?: "Sin rango",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    Column {
                        Text("Humedad", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(
                            "${formatoDecimal(UmbralesData.HUMEDAD_MIN)} – ${formatoDecimal(UmbralesData.HUMEDAD_MAX)} %",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            SeccionTitulo("Últimas mediciones")
            val colorTemp = RojoCritico
            val colorHum = Color(0xFF2F6FDB)
            val series = listOf(
                SerieGrafico("Temp. (°C)", colorTemp, mediciones.sortedBy { it.fechaHora }.map { it.fechaHora to it.temperatura }),
                SerieGrafico("Humedad (%)", colorHum, mediciones.sortedBy { it.fechaHora }.map { it.fechaHora to it.humedad })
            )
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LeyendaSeries(series)
                    GraficoLineas(series, minY = 0.0, maxY = 80.0)
                    if (mediciones.isNotEmpty()) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(formatoHora(mediciones.minOf { it.fechaHora }), style = MaterialTheme.typography.labelSmall)
                            Text(formatoHora(mediciones.maxOf { it.fechaHora }), style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            SeccionTitulo("Estado actual")
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = v.fondo)
            ) {
                Row(Modifier.padding(14.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(v.icono, contentDescription = null, tint = v.color)
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(v.etiqueta, color = v.color, style = MaterialTheme.typography.titleMedium)
                        Text(mensajeEstado(resumen), style = MaterialTheme.typography.bodySmall)
                    }
                }
            }
            Spacer(Modifier.height(4.dp))
        }

        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (puedeRegistrar) {
                Button(onClick = onRegistrarAccion, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(14.dp)) {
                    Icon(Icons.Filled.Edit, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Registrar acción")
                }
                OutlinedButton(onClick = onRegistrarMedicion, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(14.dp)) {
                    Icon(Icons.Filled.Thermostat, contentDescription = null)
                    Spacer(Modifier.width(8.dp))
                    Text("Registrar medición manual")
                }
            }
            OutlinedButton(onClick = onHistorial, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(14.dp)) {
                Text("Ver historial completo")
            }
        }
    }
}

@Composable
private fun TarjetaMedida(
    titulo: String,
    valor: String,
    icono: androidx.compose.ui.graphics.vector.ImageVector,
    estado: EstadoGalpon,
    modifier: Modifier = Modifier
) {
    val v = estado.visual()
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = v.fondo)
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icono, contentDescription = null, tint = v.color, modifier = Modifier.size(30.dp))
            Spacer(Modifier.width(10.dp))
            Column {
                Text(titulo, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(valor, style = MaterialTheme.typography.titleLarge)
                Text(
                    if (estado == EstadoGalpon.NORMAL) "Rango normal" else "Fuera de rango",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (estado == EstadoGalpon.NORMAL) VerdeOk else v.color
                )
            }
        }
    }
}

private fun mensajeEstado(r: GalponResumen): String {
    val umbral = UmbralesData.buscarPorEdad(r.edadAve)
    val partes = mutableListOf<String>()
    if (r.estadoTemperatura == EstadoGalpon.ADVERTENCIA || r.estadoTemperatura == EstadoGalpon.CRITICO) {
        val alta = umbral != null && r.temperatura > umbral.temperaturaObjetivo
        partes += if (alta) "La temperatura supera el rango permitido." else "La temperatura está bajo el rango permitido."
    }
    if (r.estadoHumedad == EstadoGalpon.ADVERTENCIA || r.estadoHumedad == EstadoGalpon.CRITICO) {
        partes += if (r.humedad > UmbralesData.HUMEDAD_MAX) "La humedad supera el rango permitido." else "La humedad está bajo el rango permitido."
    }
    return if (partes.isEmpty()) "Todas las variables están dentro de su rango." else partes.joinToString(" ")
}
