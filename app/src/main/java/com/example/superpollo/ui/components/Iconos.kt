package com.example.superpollo.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Air
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.superpollo.data.model.TipoAccion
import com.example.superpollo.ui.theme.AzulOperario
import com.example.superpollo.ui.theme.MoradoJefatura
import com.example.superpollo.ui.theme.RojoCritico
import com.example.superpollo.ui.theme.TextoSuave
import com.example.superpollo.ui.theme.VerdeOk

fun TipoAccion.icono(): ImageVector = when (this) {
    TipoAccion.REVISION -> Icons.Filled.Visibility
    TipoAccion.VENTILACION -> Icons.Filled.Air
    TipoAccion.TEMPERATURA -> Icons.Filled.Thermostat
    TipoAccion.SENSORES -> Icons.Filled.Sensors
    TipoAccion.OTRA -> Icons.Filled.MoreHoriz
}

fun TipoAccion.color(): Color = when (this) {
    TipoAccion.REVISION -> VerdeOk
    TipoAccion.VENTILACION -> AzulOperario
    TipoAccion.TEMPERATURA -> RojoCritico
    TipoAccion.SENSORES -> MoradoJefatura
    TipoAccion.OTRA -> TextoSuave
}
