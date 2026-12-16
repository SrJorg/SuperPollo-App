package com.example.superpollo.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Thermostat
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.superpollo.data.UmbralesData
import com.example.superpollo.ui.components.CampoValidado
import com.example.superpollo.ui.components.Cabecera
import com.example.superpollo.ui.components.sacudir
import com.example.superpollo.ui.model.GalponResumen
import com.example.superpollo.ui.viewmodel.MedicionFormState
import com.example.superpollo.util.formatoDecimal

@Composable
fun MedicionScreen(
    galpon: GalponResumen?,
    state: MedicionFormState,
    onTemperatura: (String) -> Unit,
    onHumedad: (String) -> Unit,
    onGuardar: () -> Unit,
    onBack: () -> Unit
) {
    val umbral = galpon?.let { UmbralesData.buscarPorEdad(it.edadAve) }
    Column(Modifier.fillMaxSize()) {
        Cabecera(
            "Registrar medición",
            subtitulo = galpon?.let { "${it.nombre} · Sector ${it.sector}" },
            onBack = onBack
        )
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                "Úsala cuando un sensor falle o para verificar en terreno. " +
                    "El estado del galpón se recalcula al guardar.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Column(Modifier.sacudir(state.intentosFallidos), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                CampoValidado(
                    valor = state.temperatura,
                    onValorChange = onTemperatura,
                    etiqueta = "Temperatura",
                    icono = Icons.Filled.Thermostat,
                    error = state.errorTemperatura,
                    teclado = KeyboardType.Decimal,
                    sufijo = "°C",
                    placeholder = umbral?.let { "Recomendado: ${formatoDecimal(it.advertenciaMinima)} – ${formatoDecimal(it.advertenciaMaxima)}" }
                )
                CampoValidado(
                    valor = state.humedad,
                    onValorChange = onHumedad,
                    etiqueta = "Humedad relativa",
                    icono = Icons.Filled.WaterDrop,
                    error = state.errorHumedad,
                    teclado = KeyboardType.Decimal,
                    imeAction = ImeAction.Done,
                    sufijo = "%",
                    placeholder = "Recomendado: ${formatoDecimal(UmbralesData.HUMEDAD_MIN)} – ${formatoDecimal(UmbralesData.HUMEDAD_MAX)}"
                )
            }
        }
        if (state.errorGuardado != null) {
            Text(
                state.errorGuardado,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
        Button(
            onClick = onGuardar,
            enabled = !state.guardando,
            modifier = Modifier.fillMaxWidth().padding(16.dp).height(52.dp),
            shape = RoundedCornerShape(14.dp)
        ) {
            if (state.guardando) CircularProgressIndicator(Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
            else Text("Guardar medición")
        }
    }
}
