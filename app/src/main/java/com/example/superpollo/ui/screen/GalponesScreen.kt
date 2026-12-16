package com.example.superpollo.ui.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Warehouse
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.superpollo.data.model.EstadoGalpon
import com.example.superpollo.ui.components.Cabecera
import com.example.superpollo.ui.components.EstadoVacio
import com.example.superpollo.ui.components.FilaFiltros
import com.example.superpollo.ui.components.GalponCard
import com.example.superpollo.ui.model.GalponResumen

private enum class FiltroGalpon(val etiqueta: String) {
    TODOS("Todos"), NORMALES("Normales"), ADVERTENCIA("Advertencia"), CRITICOS("Críticos")
}

@Composable
fun GalponesScreen(
    resumenes: List<GalponResumen>,
    onGalpon: (Int) -> Unit,
    onBack: (() -> Unit)? = null
) {
    var filtro by rememberSaveable { mutableStateOf(FiltroGalpon.TODOS) }
    var busqueda by rememberSaveable { mutableStateOf("") }
    var buscando by rememberSaveable { mutableStateOf(false) }

    fun cuantos(f: FiltroGalpon) = resumenes.count { coincide(it, f) }

    val visibles = resumenes
        .filter { coincide(it, filtro) }
        .filter {
            busqueda.isBlank() ||
                it.nombre.contains(busqueda, ignoreCase = true) ||
                it.sector.contains(busqueda, ignoreCase = true)
        }

    Column(Modifier.fillMaxSize()) {
        Cabecera("Galpones", onBack = onBack) {
            IconButton(onClick = { buscando = !buscando; if (!buscando) busqueda = "" }) {
                Icon(if (buscando) Icons.Filled.Close else Icons.Filled.Search, contentDescription = "Buscar")
            }
        }
        AnimatedVisibility(visible = buscando) {
            OutlinedTextField(
                value = busqueda,
                onValueChange = { busqueda = it },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
                placeholder = { Text("Buscar por nombre o sector") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp)
            )
        }
        FilaFiltros(
            opciones = FiltroGalpon.entries,
            seleccionada = filtro,
            etiqueta = { "${it.etiqueta} (${cuantos(it)})" },
            onSeleccion = { filtro = it },
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
        )
        if (visibles.isEmpty()) {
            EstadoVacio(Icons.Filled.Warehouse, "No hay galpones que coincidan con el filtro.")
        }
        LazyColumn(
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(visibles, key = { it.idGalpon }) { r ->
                GalponCard(r, Modifier.animateItem(), onClick = { onGalpon(r.idGalpon) })
            }
        }
    }
}

private fun coincide(r: GalponResumen, f: FiltroGalpon): Boolean = when (f) {
    FiltroGalpon.TODOS -> true
    FiltroGalpon.NORMALES -> r.estado == EstadoGalpon.NORMAL
    FiltroGalpon.ADVERTENCIA -> r.estado == EstadoGalpon.ADVERTENCIA
    FiltroGalpon.CRITICOS -> r.estado == EstadoGalpon.CRITICO
}
