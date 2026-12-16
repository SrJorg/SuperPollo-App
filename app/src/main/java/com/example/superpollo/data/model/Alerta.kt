package com.example.superpollo.data.model

enum class TipoAlerta(val etiqueta: String) {
    TEMPERATURA("Temperatura"),
    HUMEDAD("Humedad")
}


data class Alerta(
    val clave: String,
    val idGalpon: Int,
    val nombreGalpon: String,
    val sector: String,
    val tipo: TipoAlerta,
    val titulo: String,
    val detalle: String,
    val severidad: EstadoGalpon,
    val fechaHora: Long,
    val atendidaEn: Long?
) {
    val atendida: Boolean get() = atendidaEn != null
}


