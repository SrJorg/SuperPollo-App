package com.example.superpollo.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import com.example.superpollo.data.model.Accion
import com.example.superpollo.data.model.AlertaAtendida
import com.example.superpollo.data.model.FotoGalpon
import com.example.superpollo.data.model.Medicion
import com.example.superpollo.data.model.Galpon

@Database(
    entities = [Accion::class, AlertaAtendida::class, FotoGalpon::class, Medicion::class, Galpon::class],
    version = 3,
    exportSchema = false
)
abstract class SuperPolloDatabase : RoomDatabase() {

    abstract fun medicionDao(): MedicionDao
    abstract fun accionDao(): AccionDao
    abstract fun alertaAtendidaDao(): AlertaAtendidaDao
    abstract fun fotoGalponDao(): FotoGalponDao
    abstract fun galponDao(): GalponDao
}