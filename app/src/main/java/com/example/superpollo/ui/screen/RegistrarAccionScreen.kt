package com.example.superpollo.ui.screen

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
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
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.superpollo.data.model.TipoAccion
import com.example.superpollo.domain.validation.Validadores
import com.example.superpollo.ui.components.CampoValidado
import com.example.superpollo.ui.components.EstadoBadge
import com.example.superpollo.ui.components.IconoCircular
import com.example.superpollo.ui.components.color
import com.example.superpollo.ui.components.icono
import com.example.superpollo.ui.components.sacudir
import com.example.superpollo.ui.model.GalponResumen
import com.example.superpollo.ui.viewmodel.AccionFormState

@Composable
fun RegistrarAccionScreen(
    galpon: GalponResumen?,
    state: AccionFormState,
    onTipo: (TipoAccion) -> Unit,
    onComentario: (String) -> Unit,
    onConfirmar: () -> Unit,
    onCancelar: () -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f).padding(start = 12.dp)) {
                Text("Registrar acción", style = MaterialTheme.typography.titleLarge)
                Text(
                    "Selecciona el tipo de acción que realizaste y agrega un comentario (opcional).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onCancelar) { Icon(Icons.Filled.Close, contentDescription = "Cerrar") }
        }

        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (galpon != null) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(galpon.nombre, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                    EstadoBadge(galpon.estado)
                }
            }

            Column(Modifier.sacudir(state.intentosFallidos), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                TipoAccion.entries.forEach { tipo ->
                    OpcionAccion(tipo, seleccionada = state.tipo == tipo, onClick = { onTipo(tipo) })
                }
                if (state.errorTipo != null) {
                    Text(state.errorTipo, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }

            CampoValidado(
                valor = state.comentario,
                onValorChange = onComentario,
                etiqueta = if (state.tipo == TipoAccion.OTRA) "Comentario (obligatorio)" else "Comentario (opcional)",
                icono = Icons.Filled.Edit,
                error = state.errorComentario,
                placeholder = "Ej. Se ajustó la ventilación y se verificó el equipo.",
                lineas = 3,
                contador = "${state.comentario.length}/${Validadores.MAX_COMENTARIO}",
                modifier = Modifier.sacudir(state.intentosFallidos)
            )
        }

        if (state.errorGuardado != null) {
            Text(
                state.errorGuardado,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
        Row(Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            OutlinedButton(
                onClick = onCancelar,
                modifier = Modifier.weight(1f).height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) { Text("Cancelar") }
            Button(
                onClick = onConfirmar,
                enabled = !state.guardando,
                modifier = Modifier.weight(1f).height(50.dp),
                shape = RoundedCornerShape(14.dp)
            ) {
                if (state.guardando) {
                    CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                } else {
                    Text("Confirmar")
                }
            }
        }
    }
}

@Composable
private fun OpcionAccion(tipo: TipoAccion, seleccionada: Boolean, onClick: () -> Unit) {
    val fondo by animateColorAsState(
        if (seleccionada) tipo.color().copy(alpha = 0.10f) else MaterialTheme.colorScheme.surface,
        tween(250), label = "fondoOpcion"
    )
    val borde by animateColorAsState(
        if (seleccionada) tipo.color() else MaterialTheme.colorScheme.outline,
        tween(250), label = "bordeOpcion"
    )
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .selectable(selected = seleccionada, onClick = onClick, role = Role.RadioButton),
        shape = RoundedCornerShape(14.dp),
        color = fondo,
        border = BorderStroke(1.dp, borde)
    ) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            IconoCircular(tipo.icono(), tipo.color())
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(tipo.titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(tipo.descripcion, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            RadioButton(selected = seleccionada, onClick = null)
        }
    }
}
