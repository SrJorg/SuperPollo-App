package com.example.superpollo.domain

import com.example.superpollo.data.model.Rol

/** Permisos de cada rol en la app. Cada subclase sobrescribe solo lo que la diferencia. */
sealed class PerfilRol(val rol: Rol) {

    /** Puede registrar acciones y mediciones en un galpón. */
    open val puedeRegistrar: Boolean = false

    /** Recibe avisos de alertas nuevas del servidor (sondeo cada 10 s). */
    open val recibeAvisos: Boolean = false

    /** Administra galpones y usuarios. */
    open val administra: Boolean = false

    /** En el historial ve solo acciones (no alertas). */
    open val soloAccionesEnHistorial: Boolean = false

    open val tituloAlertas: String = "Alertas"

    abstract val descripcion: String

    data object Operario : PerfilRol(Rol.OPERARIO) {
        override val puedeRegistrar = true
        override val soloAccionesEnHistorial = true
        override val descripcion = "Consulta galpones, identifica alertas y registra acciones."
    }

    data object Supervisor : PerfilRol(Rol.SUPERVISOR) {
        override val puedeRegistrar = true
        override val recibeAvisos = true
        override val descripcion = "Revisa varios galpones y verifica el estado de las alertas."
    }

    data object Jefatura : PerfilRol(Rol.JEFATURA) {
        override val recibeAvisos = true
        override val tituloAlertas = "Alertas y eventos"
        override val descripcion = "Información resumida para seguimiento y decisiones."
    }

    data object Administrador : PerfilRol(Rol.ADMINISTRADOR) {
        override val administra = true
        override val tituloAlertas = "Alertas y eventos"
        override val descripcion = "Gestiona galpones y usuarios del sistema."
    }

    companion object {
        fun de(rol: Rol): PerfilRol = when (rol) {
            Rol.OPERARIO -> Operario
            Rol.SUPERVISOR -> Supervisor
            Rol.JEFATURA -> Jefatura
            Rol.ADMINISTRADOR -> Administrador
        }
    }
}
