package com.example.superpollo.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.superpollo.ui.theme.AzulPrimario

private val RojoTecho = Color(0xFFE53935)
private val Amarillo = Color(0xFFF5A623)
private val Naranjo = Color(0xFFE07B00)
private val Ojo = Color(0xFF0F1F4B)

/** Logo de SuperPollo: galpón con un pollito (el mismo dibujo del ícono). */
@Composable
fun LogoSuperPollo(modifier: Modifier = Modifier, tamano: Dp = 48.dp) {
    Canvas(modifier.size(tamano)) {
        // Coordenadas en una grilla de 72 x 72.
        val k = size.minDimension / 72f
        fun p(x: Float, y: Float) = Offset((x - 18f) * k, (y - 18f) * k)
        fun poligono(vararg puntos: Pair<Float, Float>) = Path().apply {
            puntos.forEachIndexed { i, (x, y) -> val o = p(x, y); if (i == 0) moveTo(o.x, o.y) else lineTo(o.x, o.y) }
            close()
        }
        drawRoundRect(AzulPrimario, cornerRadius = CornerRadius(14f * k))
        drawPath(poligono(28f to 52f, 54f to 31f, 80f to 52f, 80f to 80f, 28f to 80f), Color.White)
        drawPath(poligono(24f to 53f, 54f to 28f, 84f to 53f, 80f to 57f, 54f to 36f, 28f to 57f), RojoTecho)
        drawCircle(RojoTecho, 3.6f * k, p(49.6f, 52f))
        drawCircle(RojoTecho, 3.8f * k, p(54.8f, 50f))
        drawCircle(RojoTecho, 3.6f * k, p(59.6f, 52f))
        drawCircle(Amarillo, 12f * k, p(54f, 65f))
        drawPath(poligono(64f to 62f, 72f to 65.5f, 64f to 69f), Naranjo)
        drawCircle(Ojo, 2f * k, p(58f, 61.5f))
    }
}
