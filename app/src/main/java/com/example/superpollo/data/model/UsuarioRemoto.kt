package com.example.superpollo.data.model

data class UsuarioRemoto(
    val idUsuario: Int,
    val nombre: String,
    val correo: String,
    val telefono: String,
    val turno: String,
    val rol: Rol
)