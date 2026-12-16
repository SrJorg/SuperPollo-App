package com.example.superpollo.ui.screen

import android.Manifest
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Vibration
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.example.superpollo.nativo.Notificador
import com.example.superpollo.nativo.Vibracion
import com.example.superpollo.ui.components.Cabecera
import com.example.superpollo.ui.components.IconoCircular
import com.example.superpollo.ui.theme.AzulOperario
import com.example.superpollo.ui.theme.MoradoJefatura

/** Pantalla de recursos nativos: notificaciones (con permiso) y vibración. */
@Composable
fun NotificacionesScreen(
    activas: Boolean,
    onCambiar: (Boolean) -> Unit,
    mostrarMensaje: (String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var permiso by remember { mutableStateOf(Notificador.tienePermiso(context)) }

    // Si el usuario cambia el permiso desde Ajustes y vuelve, se refresca el estado.
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) { permiso = Notificador.tienePermiso(context) }

    val lanzadorPermiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { otorgado ->
        permiso = otorgado
        if (otorgado) {
            onCambiar(true)
            mostrarMensaje("Notificaciones activadas")
        } else {
            mostrarMensaje("Permiso denegado: no se enviarán notificaciones")
        }
    }

    val efectivo = activas && permiso

    Column(Modifier.fillMaxSize()) {
        Cabecera("Notificaciones y dispositivo", onBack = onBack)
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconoCircular(Icons.Filled.Notifications, AzulOperario)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Alertas críticas", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Aviso y vibración cuando una medición deja un galpón en estado crítico.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Switch(
                            checked = efectivo,
                            onCheckedChange = { quiere ->
                                if (!quiere) {
                                    onCambiar(false)
                                } else if (permiso) {
                                    onCambiar(true)
                                } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    lanzadorPermiso.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else {
                                    mostrarMensaje("Activa las notificaciones de la app en Ajustes")
                                }
                            }
                        )
                    }
                    if (!permiso) {
                        Text(
                            "El permiso de notificaciones está desactivado en el sistema.",
                            color = MaterialTheme.colorScheme.error,
                            style = MaterialTheme.typography.bodySmall
                        )
                        TextButton(onClick = {
                            context.startActivity(
                                Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
                            )
                        }) { Text("Abrir ajustes de la app") }
                    }
                    OutlinedButton(
                        onClick = {
                            if (permiso) {
                                Notificador.mostrar(context, "Prueba de alerta", "Así se verá una alerta crítica de un galpón.")
                            } else {
                                mostrarMensaje("Primero activa el permiso de notificaciones")
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) { Text("Enviar notificación de prueba") }
                }
            }

            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
            ) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconoCircular(Icons.Filled.Vibration, MoradoJefatura)
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text("Vibración", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "Se usa junto a las alertas críticas para que el operario las note aunque tenga el teléfono en el bolsillo.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    OutlinedButton(onClick = { Vibracion.vibrar(context) }, modifier = Modifier.fillMaxWidth()) {
                        Text("Probar vibración")
                    }
                }
            }
        }
    }
}
