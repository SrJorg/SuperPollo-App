package com.example.superpollo.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.superpollo.data.model.FotoGalpon
import kotlinx.coroutines.flow.Flow

@Dao
interface FotoGalponDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardar(foto: FotoGalpon)

    @Query("SELECT * FROM fotos_galpon")
    fun obtenerTodas(): Flow<List<FotoGalpon>>
}