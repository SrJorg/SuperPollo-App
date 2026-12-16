package com.example.superpollo.ui.theme

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Warning
import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.superpollo.data.model.EstadoGalpon

@Immutable
data class EstadoVisual(
    val color: Color,
    val fondo: Color,
    val etiqueta: String,
    val icono: ImageVector
)

/** Un solo lugar define cómo se ve cada estado: color, fondo, texto e ícono. */
fun EstadoGalpon.visual(): EstadoVisual = when (this) {
    EstadoGalpon.NORMAL -> EstadoVisual(VerdeOk, VerdeOkFondo, "Normal", Icons.Filled.CheckCircle)
    EstadoGalpon.ADVERTENCIA -> EstadoVisual(AmbarAdvertencia, AmbarFondo, "Advertencia", Icons.Filled.Warning)
    EstadoGalpon.CRITICO -> EstadoVisual(RojoCritico, RojoFondo, "Crítico", Icons.Filled.Error)
    EstadoGalpon.REVISAR -> EstadoVisual(GrisRevisar, GrisFondo, "Revisar", Icons.Filled.Info)
}
