package com.example.superpollo.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.superpollo.data.model.Accion
import kotlinx.coroutines.flow.Flow

@Dao
interface AccionDao {

    @Insert
    suspend fun insertar(accion: Accion): Long

    @Query("SELECT * FROM acciones ORDER BY fechaHora DESC")
    fun obtenerTodas(): Flow<List<Accion>>

    @Query("SELECT * FROM acciones WHERE id = :id")
    suspend fun obtenerPorId(id: Long): Accion?

    @Query("UPDATE acciones SET idRemoto = :idRemoto WHERE id = :id")
    suspend fun asignarIdRemoto(id: Long, idRemoto: Long)

    @Query("UPDATE acciones SET comentario = :comentario WHERE id = :id")
    suspend fun actualizarComentario(id: Long, comentario: String)

    @Query("DELETE FROM acciones WHERE id = :id")
    suspend fun eliminar(id: Long)
}
