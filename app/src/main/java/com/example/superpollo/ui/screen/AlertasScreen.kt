package com.example.superpollo.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.superpollo.data.model.Alerta
import com.example.superpollo.ui.components.AlertaItem
import com.example.superpollo.ui.components.Cabecera
import com.example.superpollo.ui.components.EstadoVacio
import com.example.superpollo.ui.components.FilaFiltros

@Composable
fun AlertasScreen(
    titulo: String,
    alertas: List<Alerta>,
    onAlerta: (Int) -> Unit,
    onBack: (() -> Unit)? = null
) {
    var pestana by rememberSaveable { mutableStateOf(0) }
    val pendientes = alertas.filter { !it.atendida }
    val atendidas = alertas.filter { it.atendida }.sortedByDescending { it.atendidaEn }
    val mostradas = if (pestana == 0) pendientes else atendidas

    Column(Modifier.fillMaxSize()) {
        Cabecera(titulo, onBack = onBack)
        FilaFiltros(
            opciones = listOf(0, 1),
            seleccionada = pestana,
            etiqueta = { if (it == 0) "Pendientes (${pendientes.size})" else "Atendidas (${atendidas.size})" },
            onSeleccion = { pestana = it },
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
        )
        if (mostradas.isEmpty()) {
            EstadoVacio(
                Icons.Filled.CheckCircle,
                if (pestana == 0) "No hay alertas pendientes." else "Aún no hay alertas atendidas."
            )
        }
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(mostradas, key = { it.clave }) { a ->
                AlertaItem(a, Modifier.animateItem(), onClick = { onAlerta(a.idGalpon) })
            }
        }
    }
}
