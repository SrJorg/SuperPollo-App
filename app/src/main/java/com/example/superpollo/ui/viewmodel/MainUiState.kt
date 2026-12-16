package com.example.superpollo.ui.viewmodel

import com.example.superpollo.data.model.PerfilUsuario
import com.example.superpollo.data.model.Rol

data class MainUiState(
    val rol: Rol? = null,
    val perfil: PerfilUsuario = PerfilUsuario(),
    val notificacionesActivas: Boolean = false,
    val idUsuario: Int? = null,
    /** false mientras DataStore todavía no responde (evita mostrar el login por un instante). */
    val sesionCargada: Boolean = false
) {
    /** Nombre para saludar y para firmar las acciones registradas. */
    val nombreVisible: String
        get() = perfil.nombre.trim().substringBefore(' ').ifBlank { rol?.titulo ?: "" }

    val autor: String
        get() = perfil.nombre.trim().ifBlank { rol?.titulo ?: "Usuario" }
}
