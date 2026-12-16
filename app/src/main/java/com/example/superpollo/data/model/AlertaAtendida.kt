package com.example.superpollo.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "alerta_atendidas")
data class AlertaAtendida(
    @PrimaryKey
    val clave: String,
    val atendidaEn: Long
)