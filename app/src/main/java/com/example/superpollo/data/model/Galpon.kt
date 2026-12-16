package com.example.superpollo.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "galpones")
data class Galpon(
    @PrimaryKey val idGalpon: Int,
    val nomGalpon: String,
    val idSector: String,
    val edadAve: Int
)