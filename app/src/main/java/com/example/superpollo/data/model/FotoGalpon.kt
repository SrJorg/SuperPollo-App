package com.example.superpollo.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "fotos_galpon")
data class FotoGalpon(
    @PrimaryKey
    val idGalpon: Int ,
    val ruta: String
)