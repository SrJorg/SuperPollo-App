package com.example.superpollo.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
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
import com.example.superpollo.data.model.Alerta
import com.example.superpollo.data.model.EstadoGalpon
import com.example.superpollo.ui.components.Cabecera
import com.example.superpollo.ui.components.EstadoBadge
import com.example.superpollo.ui.components.EstadoVacio
import com.example.superpollo.ui.components.FilaFiltros
import com.example.superpollo.util.formatoFechaHora
import com.example.superpollo.util.tiempoRelativo

/** Las tareas del operario nacen de las alertas: confirmar una tarea registra una revisión. */
@Composable
fun TareasScreen(
    alertas: List<Alerta>,
    onCompletar: (Alerta) -> Unit,
    onAbrirGalpon: (Int) -> Unit
) {
    var pestana by rememberSaveable { mutableStateOf(0) }
    val pendientes = alertas.filter { !it.atendida }
    val completadas = alertas.filter { it.atendida }.sortedByDescending { it.atendidaEn }
    val mostradas = if (pestana == 0) pendientes else completadas

    Column(Modifier.fillMaxSize()) {
        Cabecera("Tareas")
        FilaFiltros(
            opciones = listOf(0, 1),
            seleccionada = pestana,
            etiqueta = { if (it == 0) "Pendientes (${pendientes.size})" else "Completadas (${completadas.size})" },
            onSeleccion = { pestana = it },
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        )
        if (mostradas.isEmpty()) {
            EstadoVacio(
                Icons.Filled.TaskAlt,
                if (pestana == 0) "¡Sin tareas pendientes!" else "Todavía no completas ninguna tarea."
            )
        }
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(mostradas, key = { it.clave }) { a ->
                val verbo = if (a.severidad == EstadoGalpon.CRITICO) "Confirmar revisión" else "Registrar acción"
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .animateItem()
                        .clickable { onAbrirGalpon(a.idGalpon) },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Checkbox(checked = a.atendida, onCheckedChange = { if (!a.atendida) onCompletar(a) }, enabled = !a.atendida)
                        Spacer(Modifier.width(6.dp))
                        Column(Modifier.weight(1f)) {
                            Text("$verbo · ${a.nombreGalpon}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text(a.titulo, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                if (a.atendida) "Completada ${formatoFechaHora(a.atendidaEn ?: a.fechaHora)}"
                                else tiempoRelativo(a.fechaHora),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (!a.atendida) EstadoBadge(a.severidad)
                    }
                }
            }
        }
    }
}
