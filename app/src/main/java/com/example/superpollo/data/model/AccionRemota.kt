package com.example.superpollo.data.model

/** Acción tal como la guarda alertas-service. El id lo asigna el servidor. */
data class AccionRemota(
    val idGalpon: Int,
    val tipo: TipoAccion,
    val comentario: String,
    val fechaHora: Long,
    val autor: String,
    val rol: Rol?,
    val id: Long? = null
)
