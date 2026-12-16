package com.example.superpollo.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.superpollo.data.model.Medicion
import kotlinx.coroutines.flow.Flow

@Dao
interface MedicionDao {

    @Insert
    suspend fun insertar(medicion: Medicion): Long

    @Insert
    suspend fun insertarTodas(mediciones: List<Medicion>)

    @Query("SELECT * FROM mediciones ORDER BY fechaHora DESC")
    fun obtenerTodas(): Flow<List<Medicion>>

    @Query("SELECT * FROM mediciones WHERE idGalpon = :idGalpon ORDER BY fechaHora DESC LIMIT 1")
    suspend fun ultimaDeGalpon(idGalpon: Int): Medicion?

    @Query("SELECT COUNT(*) FROM mediciones")
    suspend fun contar(): Int
}