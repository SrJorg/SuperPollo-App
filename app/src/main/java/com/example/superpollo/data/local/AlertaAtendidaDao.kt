package com.example.superpollo.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.superpollo.data.model.AlertaAtendida
import kotlinx.coroutines.flow.Flow

@Dao
interface AlertaAtendidaDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertarTodas(atendidas: List<AlertaAtendida>)

    @Query("SELECT * FROM alerta_atendidas")
    fun obtenerTodas(): Flow<List<AlertaAtendida>>
}