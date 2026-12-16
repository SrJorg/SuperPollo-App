package com.example.superpollo.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.superpollo.data.model.Galpon
import kotlinx.coroutines.flow.Flow

@Dao
interface GalponDao {

    @Query("SELECT * FROM galpones ORDER BY idGalpon")
    fun observarTodos(): Flow<List<Galpon>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun guardarTodos(galpones: List<Galpon>)

    @Query("SELECT * FROM galpones WHERE idGalpon = :id")
    suspend fun obtenerPorId(id: Int): Galpon?

    @Query("SELECT COUNT(*) FROM galpones")
    suspend fun contar(): Int

    @Query("DELETE FROM galpones WHERE idGalpon = :id")
    suspend fun eliminar(id: Int)

    @Query("DELETE FROM galpones")
    suspend fun eliminarTodos()

    /** Deja en Room exactamente los galpones que tiene el servidor (también borra los eliminados allá). */
    @Transaction
    suspend fun reemplazarTodos(galpones: List<Galpon>) {
        eliminarTodos()
        guardarTodos(galpones)
    }
}
