package com.example.superpollo.ui.model

import com.example.superpollo.data.model.EstadoGalpon

data class GalponResumen(
    val idGalpon: Int,
    val nombre: String,
    val sector: String,
    val edadAve: Int,
    val idMedicion: Int,
    val temperatura: Double,
    val humedad: Double,
    val fechaHora: Long,
    val estadoTemperatura: EstadoGalpon,
    val estadoHumedad: EstadoGalpon,
    val estado: EstadoGalpon
)
