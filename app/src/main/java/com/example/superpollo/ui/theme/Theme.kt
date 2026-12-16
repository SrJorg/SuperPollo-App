package com.example.superpollo.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val EsquemaClaro = lightColorScheme(
    primary = AzulPrimario,
    onPrimary = Color.White,
    primaryContainer = AzulClaro,
    onPrimaryContainer = AzulPrimario,
    secondary = VerdeSupervisor,
    tertiary = MoradoJefatura,
    background = FondoApp,
    onBackground = TextoOscuro,
    surface = Color.White,
    onSurface = TextoOscuro,
    surfaceVariant = AzulClaro,
    onSurfaceVariant = TextoSuave,
    outline = BordeSuave,
    outlineVariant = BordeSuave,
    error = RojoCritico,
    errorContainer = RojoFondo
)

/** Tema de la app: paleta fija (azul institucional y estados verde, ámbar y rojo), sin modo oscuro. */
@Composable
fun SuperPolloTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = EsquemaClaro,
        typography = Typography,
        content = content
    )
}
