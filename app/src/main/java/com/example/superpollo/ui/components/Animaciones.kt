package com.example.superpollo.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.clickable
import androidx.compose.ui.unit.IntOffset
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.getValue
import kotlin.math.roundToInt
@Composable
fun rememberAnimadoEntrada(objetivo: Float, milisegundos: Int = 800): Float {
    val iniciado = remember { mutableStateOf(false) }
    LaunchedEffect(Unit) { iniciado.value = true }
    return animateFloatAsState(
        targetValue = if (iniciado.value) objetivo else 0f,
        animationSpec = tween(milisegundos),
        label = "entrada"
    ).value
}

/** Oscilación 1 → 0.55 → 1 para llamar la atención (estado crítico). */
@Composable
fun rememberPulso(): Float {
    val transicion = rememberInfiniteTransition(label = "pulso")
    return transicion.animateFloat(
        initialValue = 1f,
        targetValue = 0.55f,
        animationSpec = infiniteRepeatable(tween(800), RepeatMode.Reverse),
        label = "alfa"
    ).value
}

/** Sacude el componente horizontalmente cada vez que [disparador] aumenta (error de formulario). */
fun Modifier.sacudir(disparador: Int): Modifier = composed {
    val desplazamiento = remember { Animatable(0f) }
    LaunchedEffect(disparador) {
        if (disparador > 0) {
            repeat(3) {
                desplazamiento.animateTo(12f, tween(45))
                desplazamiento.animateTo(-12f, tween(45))
            }
            desplazamiento.animateTo(0f, tween(45))
        }
    }
    this.offset { IntOffset(desplazamiento.value.roundToInt(), 0) }
}

/** Clic con efecto de "hundirse" al presionar. */
fun Modifier.clicConRebote(onClick: () -> Unit): Modifier = composed {
    val fuente = remember { MutableInteractionSource() }
    val presionado by fuente.collectIsPressedAsState()
    val escala by animateFloatAsState(if (presionado) 0.97f else 1f, tween(120), label = "rebote")
    this.scale(escala).clickable(interactionSource = fuente, indication = null, onClick = onClick)
}

fun Modifier.aparecer(milisegundos: Int = 600): Modifier = composed {
    val alfa = rememberAnimadoEntrada((1f), milisegundos)
    this.alpha(alfa)
}

/** Aparición que se reinicia cada vez que [disparador] cambia (por ejemplo, al tocar un botón). */
fun Modifier.aparecerCon(disparador: Int, milisegundos: Int = 600): Modifier = composed {
    val alfa = remember { Animatable(0f) }
    LaunchedEffect(disparador) {
        alfa.snapTo(0f)
        alfa.animateTo(1f, tween(milisegundos))
    }
    this.alpha(alfa.value)
}
