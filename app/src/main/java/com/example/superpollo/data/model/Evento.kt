package com.example.superpollo.data.model

enum class TipoEvento { ACCION, ALERTA }

data class Evento(
    val id: String,
    val tipo: TipoEvento,
    val idGalpon: Int,
    val titulo: String,
    val detalle: String,
    val fechaHora: Long,
    val etiqueta: String,
    val severidad: EstadoGalpon?
)
