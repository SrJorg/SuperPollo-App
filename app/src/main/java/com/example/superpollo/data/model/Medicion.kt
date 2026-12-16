package com.example.superpollo.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
@Entity(tableName = "mediciones")
data class Medicion (
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val idGalpon: Int,
    val temperatura: Double,
    val humedad: Double,
    val fechaHora: Long
)
