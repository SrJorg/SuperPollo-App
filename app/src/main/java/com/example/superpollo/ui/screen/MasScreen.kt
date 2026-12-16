package com.example.superpollo.ui.screen

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Warehouse
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.superpollo.data.model.Rol
import com.example.superpollo.ui.components.IconoCircular
import com.example.superpollo.ui.components.Cabecera
import com.example.superpollo.ui.components.clicConRebote
import com.example.superpollo.ui.theme.AzulOperario
import com.example.superpollo.ui.theme.MoradoJefatura
import com.example.superpollo.ui.theme.NaranjaAdministrador
import com.example.superpollo.ui.theme.RojoCritico
import com.example.superpollo.ui.theme.TextoSuave
import com.example.superpollo.ui.theme.VerdeSupervisor
import com.example.superpollo.ui.viewmodel.MainUiState

private data class OpcionMas(
    val icono: ImageVector,
    val color: Color,
    val titulo: String,
    val descripcion: String,
    val onClick: () -> Unit
)

@Composable
fun MasScreen(
    estado: MainUiState,
    onHistorial: () -> Unit,
    onReportes: () -> Unit,
    onAlertas: () -> Unit,
    onGalpones: () -> Unit,
    onPerfil: () -> Unit,
    onNotificaciones: () -> Unit,
    onCerrarSesion: () -> Unit,
    onContactos: () -> Unit,
    onGestionGalpones: () -> Unit = {},
    onGestionUsuarios: () -> Unit = {},
) {
    val rol = estado.rol
    val opciones = buildList {
        when (rol) {
            Rol.OPERARIO -> {
                add(OpcionMas(Icons.Filled.History, AzulOperario, "Historial de acciones", "Acciones realizadas en los galpones", onHistorial))
                add(OpcionMas(Icons.Filled.Phone, AzulOperario, "Contacto del supervisor", "Supervisores responsables y su teléfono", onContactos))
            }
            Rol.SUPERVISOR -> {
                add(OpcionMas(Icons.Filled.Warehouse, VerdeSupervisor, "Galpones", "Estado de todos los galpones", onGalpones))
                add(OpcionMas(Icons.Filled.Assessment, VerdeSupervisor, "Reportes", "Indicadores y resumen operativo", onReportes))
            }
            Rol.JEFATURA -> {
                add(OpcionMas(Icons.Filled.NotificationsActive, MoradoJefatura, "Alertas y eventos", "Alertas activas y atendidas", onAlertas))
                add(OpcionMas(Icons.Filled.History, MoradoJefatura, "Historial de eventos", "Registro cronológico de lo ocurrido", onHistorial))
                add(OpcionMas(Icons.Filled.Assessment, MoradoJefatura, "Reportes", "Indicadores clave para decidir", onReportes))
            }
            Rol.ADMINISTRADOR -> {
                add(OpcionMas(Icons.Filled.Warehouse, NaranjaAdministrador, "Gestionar galpones", "Crear, editar y eliminar galpones", onGestionGalpones))
                add(OpcionMas(Icons.Filled.Group, NaranjaAdministrador, "Gestionar usuarios", "Cambiar roles o eliminar usuarios", onGestionUsuarios))
                add(OpcionMas(Icons.Filled.History, NaranjaAdministrador, "Historial de eventos", "Registro cronológico de lo ocurrido", onHistorial))
                add(OpcionMas(Icons.Filled.Assessment, NaranjaAdministrador, "Reportes", "Indicadores y resumen operativo", onReportes))
            }
            null -> Unit
        }
        add(OpcionMas(Icons.Filled.Person, TextoSuave, "Mi perfil", "Nombre, correo, teléfono y turno (se guarda en el servidor)", onPerfil))
        add(OpcionMas(Icons.Filled.Notifications, TextoSuave, "Notificaciones y dispositivo", "Alertas, vibración y permisos", onNotificaciones))
        add(OpcionMas(Icons.AutoMirrored.Filled.Logout, RojoCritico, "Cerrar sesión", "Salir de tu cuenta en este teléfono", onCerrarSesion))
    }

    Column(Modifier.fillMaxSize()) {
        Cabecera("Más")
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Card(
                shape = RoundedCornerShape(18.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Row(Modifier.padding(16.dp).fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        Modifier.size(52.dp).background(MaterialTheme.colorScheme.primary, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            estado.autor.firstOrNull()?.uppercase() ?: "?",
                            color = Color.White,
                            style = MaterialTheme.typography.titleLarge
                        )
                    }
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(estado.autor, style = MaterialTheme.typography.titleMedium)
                        Text(
                            "${rol?.titulo ?: ""}" + if (estado.perfil.turno.isNotBlank()) " · Turno ${estado.perfil.turno}" else "",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
            opciones.forEach { op ->
                Card(
                    modifier = Modifier.fillMaxWidth().clicConRebote(op.onClick),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                ) {
                    Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
                        IconoCircular(op.icono, op.color)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(op.titulo, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                            Text(op.descripcion, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
                    }
                }
            }
        }
    }
}
