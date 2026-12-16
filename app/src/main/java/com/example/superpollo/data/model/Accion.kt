package com.example.superpollo.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TipoAccion(val titulo: String, val descripcion: String) {
    REVISION("Revisión realizada", "Verifiqué el estado del galpón"),
    VENTILACION("Ajuste de ventilación", "Modifiqué la ventilación"),
    TEMPERATURA("Ajuste de temperatura", "Realicé ajuste en el sistema"),
    SENSORES("Verificación de sensores", "Revisé el funcionamiento de los sensores"),
    OTRA("Otra acción", "Agregar comentario")
}

@Entity(tableName = "acciones")
data class Accion(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val idGalpon: Int,
    val tipo: TipoAccion,
    val comentario: String,
    val fechaHora: Long,
    val autor: String,
    val rol: Rol?,
    /** Id de la acción en alertas-service, cuando ya se sincronizó. */
    val idRemoto: Long? = null
)
