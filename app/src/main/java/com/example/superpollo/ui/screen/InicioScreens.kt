package com.example.superpollo.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import com.example.superpollo.ui.components.clicConRebote
import com.example.superpollo.ui.components.IconoCircular
import com.example.superpollo.ui.theme.NaranjaAdministrador
import androidx.compose.material.icons.filled.Warehouse
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Business
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Engineering
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.superpollo.data.model.Alerta
import com.example.superpollo.data.model.EstadoGalpon
import com.example.superpollo.domain.Indicadores
import com.example.superpollo.ui.components.AlertaItem
import com.example.superpollo.ui.components.BannerAnimado
import com.example.superpollo.ui.components.BarraComparativa
import com.example.superpollo.ui.components.GalponCard
import com.example.superpollo.ui.components.SeccionTitulo
import com.example.superpollo.ui.components.TarjetaEstado
import com.example.superpollo.ui.model.GalponResumen
import com.example.superpollo.ui.theme.AzulOperario
import com.example.superpollo.ui.theme.MoradoJefatura
import com.example.superpollo.ui.theme.VerdeOk
import com.example.superpollo.ui.theme.VerdeOkFondo
import com.example.superpollo.ui.theme.VerdeSupervisor
import com.example.superpollo.ui.theme.RojoCritico
import com.example.superpollo.ui.theme.RojoFondo
import com.example.superpollo.ui.theme.visual

@Composable
private fun EncabezadoSaludo(
    saludo: String,
    subtitulo: String,
    icono: ImageVector,
    color: Color,
    pendientes: Int,
    onCampana: () -> Unit
) {
    Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(46.dp).background(color, CircleShape), contentAlignment = Alignment.Center) {
            Icon(icono, contentDescription = null, tint = Color.White)
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(saludo, style = MaterialTheme.typography.titleLarge)
            Text(subtitulo, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        IconButton(onClick = onCampana) {
            BadgedBox(badge = { if (pendientes > 0) Badge { Text("$pendientes") } }) {
                Icon(Icons.Filled.Notifications, contentDescription = "Alertas pendientes")
            }
        }
    }
}

@Composable
private fun CuadriculaEstado(ind: Indicadores, mostrarPorcentaje: Boolean = false) {
    fun pct(n: Int) = if (mostrarPorcentaje && ind.total > 0) n * 100 / ind.total else null
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TarjetaEstado(ind.normales, "Normales", EstadoGalpon.NORMAL, Modifier.weight(1f), pct(ind.normales))
            TarjetaEstado(ind.advertencia, "En advertencia", EstadoGalpon.ADVERTENCIA, Modifier.weight(1f), pct(ind.advertencia))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            TarjetaEstado(ind.criticos, "Críticos", EstadoGalpon.CRITICO, Modifier.weight(1f), pct(ind.criticos))
            TarjetaEstado(ind.revision, "Revisión", EstadoGalpon.REVISAR, Modifier.weight(1f), pct(ind.revision))
        }
    }
}

@Composable
fun InicioOperarioScreen(
    nombre: String,
    turno: String,
    indicadores: Indicadores,
    resumenes: List<GalponResumen>,
    pendientes: Int,
    onGalpon: (Int) -> Unit,
    onVerAlertas: () -> Unit,
    onVerGalpones: () -> Unit,
    clima: @Composable () -> Unit = {}
) {
    val requierenAtencion = indicadores.criticos + indicadores.advertencia
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            EncabezadoSaludo(
                "Hola, $nombre", "Operario · Turno ${turno.ifBlank { "mañana" }}",
                Icons.Filled.Engineering, AzulOperario, pendientes, onVerAlertas
            )
        }
        item { clima() }
        item {
            BannerAnimado(visible = requierenAtencion > 0) {
                Card(
                    modifier = Modifier.fillMaxWidth().clickable(onClick = onVerAlertas),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = RojoFondo),
                    border = BorderStroke(1.dp, RojoCritico.copy(alpha = 0.4f))
                ) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Warning, contentDescription = null, tint = RojoCritico, modifier = Modifier.size(32.dp))
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                "$requierenAtencion galpones requieren atención",
                                style = MaterialTheme.typography.titleMedium
                            )
                            Text(
                                "Revisa las alertas y confirma las acciones.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                    }
                }
            }
        }
        item { SeccionTitulo("Estado general") }
        item { CuadriculaEstado(indicadores) }
        item { SeccionTitulo("Galpones", accion = "Ver todos", onAccion = onVerGalpones) }
        items(resumenes.take(4), key = { it.idGalpon }) { r ->
            GalponCard(r, onClick = { onGalpon(r.idGalpon) })
        }
    }
}

@Composable
fun InicioSupervisorScreen(
    nombre: String,
    turno: String,
    indicadores: Indicadores,
    resumenes: List<GalponResumen>,
    alertas: List<Alerta>,
    onAlerta: (Int) -> Unit,
    onVerAlertas: () -> Unit,
    onVerGalpones: () -> Unit,
    clima: @Composable () -> Unit = {}
) {
    val pendientes = alertas.filter { !it.atendida }
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            EncabezadoSaludo(
                "Hola, $nombre", "Turno ${turno.ifBlank { "mañana" }} · Operación avícola",
                Icons.Filled.Assessment, VerdeSupervisor, pendientes.size, onVerAlertas
            )
        }
        item { clima() }
        item { SeccionTitulo("Estado general de los galpones", accion = "Ver galpones", onAccion = onVerGalpones) }
        item { CuadriculaEstado(indicadores) }
        item { SeccionTitulo("Alertas críticas recientes", accion = "Ver todas", onAccion = onVerAlertas) }
        if (pendientes.isEmpty()) {
            item {
                Text(
                    "No hay alertas pendientes. ¡Buen trabajo!",
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
        items(pendientes.take(3), key = { it.clave }) { a ->
            AlertaItem(a, onClick = { onAlerta(a.idGalpon) })
        }
        item { SeccionTitulo("Resumen por sector") }
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    resumenes.sortedBy { it.sector }.forEach { r ->
                        val fraccion = when (r.estado) {
                            EstadoGalpon.NORMAL -> 0.35f
                            EstadoGalpon.ADVERTENCIA -> 0.65f
                            EstadoGalpon.CRITICO -> 1f
                            EstadoGalpon.REVISAR -> 0.2f
                        }
                        BarraComparativa("Sector ${r.sector}", r.estado.visual().etiqueta, fraccion, r.estado.visual().color)
                    }
                }
            }
        }
    }
}

@Composable
fun InicioJefaturaScreen(
    nombre: String,
    indicadores: Indicadores,
    alertas: List<Alerta>,
    onAlerta: (Int) -> Unit,
    onVerAlertas: () -> Unit,
    clima: @Composable () -> Unit = {}
) {
    val pendientes = alertas.filter { !it.atendida }
    val estable = indicadores.criticos == 0
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            EncabezadoSaludo(
                "Hola, $nombre", "Vista ejecutiva",
                Icons.Filled.Business, MoradoJefatura, pendientes.size, onVerAlertas
            )
        }
        item { clima() }
        item {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = if (estable) VerdeOkFondo else RojoFondo)
            ) {
                Row(Modifier.padding(14.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        if (estable) Icons.Filled.CheckCircle else Icons.Filled.Warning,
                        contentDescription = null,
                        tint = if (estable) VerdeOk else RojoCritico
                    )
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            if (estable) "La operación se mantiene estable" else "La operación requiere seguimiento",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            "${indicadores.criticos} galpones con estado crítico",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        item { SeccionTitulo("Estado general de la operación") }
        item { CuadriculaEstado(indicadores, mostrarPorcentaje = true) }
        item { SeccionTitulo("Alertas principales", accion = "Ver todas", onAccion = onVerAlertas) }
        items(pendientes.take(3), key = { it.clave }) { a ->
            AlertaItem(a, onClick = { onAlerta(a.idGalpon) })
        }
    }
}

@Composable
private fun AccesoAdmin(icono: ImageVector, titulo: String, descripcion: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clicConRebote(onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
    ) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            IconoCircular(icono, NaranjaAdministrador)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(descripcion, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
        }
    }
}

@Composable
fun InicioAdministradorScreen(
    nombre: String,
    indicadores: Indicadores,
    pendientes: Int,
    onGestionGalpones: () -> Unit,
    onGestionUsuarios: () -> Unit,
    onVerAlertas: () -> Unit,
    clima: @Composable () -> Unit = {}
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = androidx.compose.foundation.layout.PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            EncabezadoSaludo(
                "Hola, $nombre", "Administración del sistema",
                Icons.Filled.AdminPanelSettings, NaranjaAdministrador, pendientes, onVerAlertas
            )
        }
        item { clima() }
        item { SeccionTitulo("Gestión") }
        item {
            AccesoAdmin(Icons.Filled.Warehouse, "Galpones", "Crear, editar y eliminar galpones (${indicadores.total} registrados)", onGestionGalpones)
        }
        item {
            AccesoAdmin(Icons.Filled.Group, "Usuarios", "Ver usuarios, cambiar su rol o eliminarlos", onGestionUsuarios)
        }
        item { SeccionTitulo("Estado general de la operación") }
        item { CuadriculaEstado(indicadores, mostrarPorcentaje = true) }
    }
}
