package com.example.superpollo.data.model

// Cuerpos que se envían a los microservicios.

data class LoginRequest(val correo: String, val password: String)

data class RegistroRequest(
    val nombre: String,
    val correo: String,
    val telefono: String,
    val turno: String,
    val password: String
)

data class PerfilRequest(val nombre: String, val correo: String, val telefono: String, val turno: String)

data class CambioRolRequest(val rol: Rol)

data class RecuperarRequest(val correo: String)

data class RestablecerRequest(val correo: String, val codigo: String, val nuevaPassword: String)

data class GalponRequest(val nomGalpon: String, val idSector: String, val edadAve: Int)

data class ComentarioRequest(val comentario: String)

data class MensajeRespuesta(val mensaje: String?)

/** Sesión del usuario que inició sesión (se guarda en DataStore). */
data class SesionUsuario(
    val idUsuario: Int,
    val rol: Rol
)
