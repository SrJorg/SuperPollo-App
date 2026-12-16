package com.example.superpollo.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.runtime.remember
import com.example.superpollo.data.model.Accion
import com.example.superpollo.data.model.TipoAccion
import com.example.superpollo.domain.validation.Validadores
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
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.unit.dp
import com.example.superpollo.data.model.EstadoGalpon
import com.example.superpollo.data.model.Evento
import com.example.superpollo.data.model.Galpon
import com.example.superpollo.data.model.TipoEvento
import com.example.superpollo.ui.components.Cabecera
import com.example.superpollo.ui.components.EstadoBadge
import com.example.superpollo.ui.components.EstadoVacio
import com.example.superpollo.ui.components.FilaFiltros
import com.example.superpollo.ui.components.IconoCircular
import com.example.superpollo.ui.theme.AzulOperario
import com.example.superpollo.ui.theme.VerdeOk
import com.example.superpollo.ui.theme.visual
import com.example.superpollo.util.formatoFechaHora

private enum class FiltroEvento(val etiqueta: String) {
    TODOS("Todos"), ALERTAS("Alertas"), ACCIONES("Acciones")
}

@Composable
fun HistorialScreen(
    titulo: String,
    eventos: List<Evento>,
    galpones: List<Galpon>,
    soloAcciones: Boolean,
    acciones: List<Accion> = emptyList(),
    autorActual: String = "",
    onEditarAccion: (Accion, String) -> Unit = { _, _ -> },
    onEliminarAccion: (Accion) -> Unit = {},
    onBack: (() -> Unit)? = null
) {
    // Solo se pueden editar o eliminar las acciones que registró el usuario de la sesión.
    val propias = acciones.filter { it.autor == autorActual }.associateBy { "a${it.id}" }
    var editando by remember { mutableStateOf<Accion?>(null) }
    var porEliminar by remember { mutableStateOf<Accion?>(null) }

    var filtro by rememberSaveable { mutableStateOf(FiltroEvento.TODOS) }
    var galponElegido by rememberSaveable { mutableStateOf(0) } // 0 = todos
    var menuAbierto by rememberSaveable { mutableStateOf(false) }

    val visibles = eventos
        .filter { !soloAcciones || it.tipo == TipoEvento.ACCION }
        .filter {
            when (filtro) {
                FiltroEvento.TODOS -> true
                FiltroEvento.ALERTAS -> it.tipo == TipoEvento.ALERTA
                FiltroEvento.ACCIONES -> it.tipo == TipoEvento.ACCION
            }
        }
        .filter { galponElegido == 0 || it.idGalpon == galponElegido }

    Column(Modifier.fillMaxSize()) {
        Cabecera(titulo, onBack = onBack)
        if (!soloAcciones) {
            FilaFiltros(
                opciones = FiltroEvento.entries,
                seleccionada = filtro,
                etiqueta = { it.etiqueta },
                onSeleccion = { filtro = it },
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )
        }
        Column(Modifier.padding(horizontal = 16.dp, vertical = 4.dp)) {
            OutlinedButton(onClick = { menuAbierto = true }, shape = RoundedCornerShape(12.dp)) {
                Text(galpones.firstOrNull { it.idGalpon == galponElegido }?.nomGalpon ?: "Todos los galpones")
                Icon(Icons.Filled.ArrowDropDown, contentDescription = null)
            }
            DropdownMenu(expanded = menuAbierto, onDismissRequest = { menuAbierto = false }) {
                DropdownMenuItem(text = { Text("Todos los galpones") }, onClick = { galponElegido = 0; menuAbierto = false })
                galpones.forEach { g ->
                    DropdownMenuItem(text = { Text(g.nomGalpon) }, onClick = { galponElegido = g.idGalpon; menuAbierto = false })
                }
            }
        }
        if (visibles.isEmpty()) {
            EstadoVacio(Icons.Filled.History, "No hay registros con estos filtros.")
        }
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(visibles, key = { it.id }) { e ->
                Card(
                    modifier = Modifier.fillMaxWidth().animateItem(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        val sev = e.severidad
                        when {
                            e.tipo == TipoEvento.ACCION -> IconoCircular(Icons.Filled.History, AzulOperario)
                            e.etiqueta == "Atendida" -> IconoCircular(Icons.Filled.History, VerdeOk)
                            sev != null -> IconoCircular(sev.visual().icono, sev.visual().color)
                            else -> IconoCircular(Icons.Filled.Warning, AzulOperario)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(e.titulo, style = MaterialTheme.typography.titleMedium)
                            Text(e.detalle, style = MaterialTheme.typography.bodyMedium)
                            Text(
                                formatoFechaHora(e.fechaHora),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        val propia = propias[e.id]
                        if (propia != null) {
                            IconButton(onClick = { editando = propia }) {
                                Icon(Icons.Filled.Edit, contentDescription = "Editar comentario")
                            }
                            IconButton(onClick = { porEliminar = propia }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Eliminar acción", tint = MaterialTheme.colorScheme.error)
                            }
                        } else when {
                            e.etiqueta == "Pendiente" && sev != null -> EstadoBadge(sev)
                            else -> EstadoBadge(EstadoGalpon.NORMAL, texto = e.etiqueta)
                        }
                    }
                }
            }
        }
    }

    editando?.let { a ->
        DialogoEditarComentario(
            accion = a,
            onGuardar = { texto -> onEditarAccion(a, texto); editando = null },
            onCancelar = { editando = null }
        )
    }
    porEliminar?.let { a ->
        DialogoConfirmar(
            "Eliminar acción",
            "Se eliminará \"${a.tipo.titulo}\" del historial y del servidor. ¿Continuar?",
            "Eliminar",
            onConfirmar = { onEliminarAccion(a); porEliminar = null },
            onCancelar = { porEliminar = null }
        )
    }
}

@Composable
private fun DialogoEditarComentario(accion: Accion, onGuardar: (String) -> Unit, onCancelar: () -> Unit) {
    var texto by remember { mutableStateOf(accion.comentario) }
    val error = Validadores.comentario(texto, obligatorio = accion.tipo == TipoAccion.OTRA)
    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text("Editar comentario") },
        text = {
            OutlinedTextField(
                value = texto,
                onValueChange = { texto = it },
                label = { Text(accion.tipo.titulo) },
                isError = error != null,
                supportingText = { Text(error ?: "${texto.length}/${Validadores.MAX_COMENTARIO}") },
                minLines = 2
            )
        },
        confirmButton = {
            TextButton(onClick = { onGuardar(texto.trim()) }, enabled = error == null) { Text("Guardar") }
        },
        dismissButton = { TextButton(onClick = onCancelar) { Text("Cancelar") } }
    )
}
