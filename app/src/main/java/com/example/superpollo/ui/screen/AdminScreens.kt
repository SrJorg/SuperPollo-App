package com.example.superpollo.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warehouse
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.superpollo.data.model.Galpon
import com.example.superpollo.data.model.Rol
import com.example.superpollo.data.model.UsuarioRemoto
import com.example.superpollo.ui.components.BotonPrincipal
import com.example.superpollo.ui.components.Cabecera
import com.example.superpollo.ui.components.CampoValidado
import com.example.superpollo.ui.components.EstadoVacio
import com.example.superpollo.ui.components.IconoCircular
import com.example.superpollo.ui.components.MensajeError
import com.example.superpollo.ui.components.sacudir
import com.example.superpollo.ui.theme.NaranjaAdministrador
import com.example.superpollo.ui.viewmodel.GalponFormState
import com.example.superpollo.ui.viewmodel.GestionGalponesState
import com.example.superpollo.ui.viewmodel.GestionUsuariosState

/** Diálogo de confirmación para acciones que no se pueden deshacer. */
@Composable
fun DialogoConfirmar(titulo: String, texto: String, confirmar: String, onConfirmar: () -> Unit, onCancelar: () -> Unit) {
    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text(titulo) },
        text = { Text(texto) },
        confirmButton = {
            TextButton(onClick = onConfirmar) { Text(confirmar, color = MaterialTheme.colorScheme.error) }
        },
        dismissButton = { TextButton(onClick = onCancelar) { Text("Cancelar") } }
    )
}

@Composable
fun GestionGalponesScreen(
    state: GestionGalponesState,
    onSincronizar: () -> Unit,
    onNuevo: () -> Unit,
    onEditar: (Galpon) -> Unit,
    onEliminar: (Galpon) -> Unit,
    onBack: (() -> Unit)?
) {
    var porEliminar by remember { mutableStateOf<Galpon?>(null) }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            Cabecera("Gestionar galpones", subtitulo = "Los cambios se guardan en el servidor", onBack = onBack) {
                IconButton(onClick = onSincronizar) { Icon(Icons.Filled.Refresh, contentDescription = "Actualizar") }
            }
            if (state.cargando) LinearProgressIndicator(Modifier.fillMaxWidth())
            MensajeError(state.error, Modifier.padding(horizontal = 16.dp))
            if (state.galpones.isEmpty() && !state.cargando) {
                EstadoVacio(Icons.Filled.Warehouse, "No hay galpones registrados.")
            }
            LazyColumn(
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 88.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(state.galpones, key = { it.idGalpon }) { g ->
                    Card(
                        modifier = Modifier.fillMaxWidth().animateItem(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                            IconoCircular(Icons.Filled.Warehouse, NaranjaAdministrador)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(g.nomGalpon, style = MaterialTheme.typography.titleMedium)
                                Text(
                                    "Sector ${g.idSector} · ${g.edadAve} días",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onEditar(g) }) { Icon(Icons.Filled.Edit, contentDescription = "Editar ${g.nomGalpon}") }
                            IconButton(onClick = { porEliminar = g }) {
                                Icon(Icons.Filled.Delete, contentDescription = "Eliminar ${g.nomGalpon}", tint = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }
        }
        ExtendedFloatingActionButton(
            onClick = onNuevo,
            icon = { Icon(Icons.Filled.Add, contentDescription = null) },
            text = { Text("Nuevo galpón") },
            modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)
        )
    }

    porEliminar?.let { g ->
        DialogoConfirmar(
            "Eliminar galpón",
            "Se eliminará ${g.nomGalpon} del servidor y de todos los teléfonos al sincronizar. ¿Continuar?",
            "Eliminar",
            onConfirmar = { onEliminar(g); porEliminar = null },
            onCancelar = { porEliminar = null }
        )
    }
}

@Composable
fun GalponFormScreen(
    state: GalponFormState,
    onNombre: (String) -> Unit,
    onSector: (String) -> Unit,
    onEdad: (String) -> Unit,
    onGuardar: () -> Unit,
    onBack: () -> Unit
) {
    Column(Modifier.fillMaxSize()) {
        Cabecera(if (state.esEdicion) "Editar galpón" else "Nuevo galpón", onBack = onBack)
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Column(Modifier.sacudir(state.intentosFallidos), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                CampoValidado(state.nombre, onNombre, "Nombre del galpón", Icons.Filled.Badge, state.errorNombre, placeholder = "Galpón 7")
                CampoValidado(state.sector, onSector, "Sector", Icons.Filled.Map, state.errorSector, placeholder = "3A")
                CampoValidado(
                    state.edad, onEdad, "Edad de las aves", Icons.Filled.CalendarMonth, state.errorEdad,
                    teclado = KeyboardType.Number, imeAction = ImeAction.Done, sufijo = "días", contador = "Entre 1 y 42 días"
                )
            }
            MensajeError(state.errorGuardado)
        }
        BotonPrincipal(if (state.esEdicion) "Guardar cambios" else "Crear galpón", state.guardando, onGuardar, Modifier.padding(16.dp))
    }
}

@Composable
fun GestionUsuariosScreen(
    state: GestionUsuariosState,
    idUsuarioActual: Int?,
    onReintentar: () -> Unit,
    onCambiarRol: (UsuarioRemoto, Rol) -> Unit,
    onEliminar: (UsuarioRemoto) -> Unit,
    onBack: (() -> Unit)?
) {
    var porEliminar by remember { mutableStateOf<UsuarioRemoto?>(null) }

    Column(Modifier.fillMaxSize()) {
        Cabecera("Gestionar usuarios", subtitulo = "${state.usuarios.size} usuarios registrados", onBack = onBack) {
            IconButton(onClick = onReintentar) { Icon(Icons.Filled.Refresh, contentDescription = "Actualizar") }
        }
        if (state.cargando) LinearProgressIndicator(Modifier.fillMaxWidth())
        MensajeError(state.error, Modifier.padding(horizontal = 16.dp))
        if (state.usuarios.isEmpty() && !state.cargando) {
            EstadoVacio(Icons.Filled.Group, "No hay usuarios para mostrar.")
        }
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(state.usuarios, key = { it.idUsuario }) { u ->
                val esYo = u.idUsuario == idUsuarioActual
                var menuRol by remember { mutableStateOf(false) }
                Card(
                    modifier = Modifier.fillMaxWidth().animateItem(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Column(Modifier.padding(12.dp)) {
                        Text(u.nombre + if (esYo) " (tú)" else "", style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${u.correo} · Turno ${u.turno}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box {
                                OutlinedButton(onClick = { menuRol = true }, enabled = !esYo, shape = RoundedCornerShape(12.dp)) {
                                    Text(u.rol.titulo)
                                }
                                DropdownMenu(expanded = menuRol, onDismissRequest = { menuRol = false }) {
                                    Rol.entries.forEach { r ->
                                        DropdownMenuItem(
                                            text = { Text(r.titulo) },
                                            onClick = { menuRol = false; onCambiarRol(u, r) }
                                        )
                                    }
                                }
                            }
                            Spacer(Modifier.weight(1f))
                            if (!esYo) {
                                IconButton(onClick = { porEliminar = u }) {
                                    Icon(Icons.Filled.Delete, contentDescription = "Eliminar ${u.nombre}", tint = MaterialTheme.colorScheme.error)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    porEliminar?.let { u ->
        DialogoConfirmar(
            "Eliminar usuario",
            "${u.nombre} ya no podrá iniciar sesión. ¿Continuar?",
            "Eliminar",
            onConfirmar = { onEliminar(u); porEliminar = null },
            onCancelar = { porEliminar = null }
        )
    }
}
