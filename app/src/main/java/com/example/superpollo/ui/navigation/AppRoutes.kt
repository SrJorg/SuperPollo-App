package com.example.superpollo.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Assignment
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Warehouse
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.superpollo.data.model.Rol

object AppRoutes {

    const val LOGIN = "Login"
    const val REGISTRO = "Registro"
    const val RECUPERAR = "Recuperar"
    const val GESTION_GALPONES = "GestionGalpones"
    const val GESTION_USUARIOS = "GestionUsuarios"
    const val GALPON_FORM = "galponForm?id={id}"
    const val INICIO = "Inicio"
    const val ALERTAS = "Alertas"
    const val TAREAS = "Tareas"
    const val HISTORIAL = "Historial"
    const val MAS = "Mas"
    const val GALPONES = "Galpones"
    const val INDICADORES = "Indicadores"
    const val REPORTES = "Reportes"
    const val NOTIFICACIONES = "Notificaciones"
    const val PERFIL = "Perfil"
    const val DETALLE = "galpon/{id}"
    const val REGISTRAR = "registrar/{id}"
    const val MEDICION = "medicion/{id}"
    const val CONFIRMACION = "confirmacion/{id}"
    const val GALPONES_REMOTOS = "GalponesRemotos"

    const val CONTACTOS = "Contactos"

    fun detalle(id: Int) = "galpon/$id"
    fun registrar(id: Int) = "registrar/$id"
    fun medicion(id: Int) = "medicion/$id"
    fun confirmacion(id: Long) = "confirmacion/$id"
    /** Sin id = nuevo galpón. */
    fun galponForm(id: Int? = null) = if (id == null) "galponForm" else "galponForm?id=$id"

    /** Pantallas que se ven sin sesión iniciada. */
    val SIN_SESION = setOf(LOGIN, REGISTRO, RECUPERAR)

    val SIN_BARRA = SIN_SESION + setOf(REGISTRAR, MEDICION, CONFIRMACION, GALPON_FORM)
}

data class BottomNavItem(
    val ruta: String,
    val etiqueta: String,
    val icono: ImageVector
)
fun itemsPorRol(rol: Rol?): List<BottomNavItem> = when (rol) {
    Rol.OPERARIO -> listOf(
        BottomNavItem(AppRoutes.INICIO, "Inicio", Icons.Filled.Home),
        BottomNavItem(AppRoutes.ALERTAS, "Alertas", Icons.Filled.Notifications),
        BottomNavItem(AppRoutes.TAREAS, "Tareas", Icons.Filled.Assignment),
        BottomNavItem(AppRoutes.GALPONES_REMOTOS, "Servidor", Icons.Filled.Cloud),
        BottomNavItem(AppRoutes.MAS, "Más", Icons.Filled.MoreHoriz)
    )
    Rol.SUPERVISOR -> listOf(
        BottomNavItem(AppRoutes.INICIO, "Inicio", Icons.Filled.Dashboard),
        BottomNavItem(AppRoutes.ALERTAS, "Alertas", Icons.Filled.NotificationsActive),
        BottomNavItem(AppRoutes.HISTORIAL, "Historial", Icons.Filled.History),
        BottomNavItem(AppRoutes.GALPONES_REMOTOS, "Servidor", Icons.Filled.Cloud),
        BottomNavItem(AppRoutes.MAS, "Más", Icons.Filled.MoreHoriz)
    )
    Rol.JEFATURA -> listOf(
        BottomNavItem(AppRoutes.INICIO, "Inicio", Icons.Filled.Dashboard),
        BottomNavItem(AppRoutes.GALPONES, "Galpones", Icons.Filled.Warehouse),
        BottomNavItem(AppRoutes.INDICADORES, "Indicadores", Icons.Filled.BarChart),
        BottomNavItem(AppRoutes.GALPONES_REMOTOS, "Servidor", Icons.Filled.Cloud),
        BottomNavItem(AppRoutes.MAS, "Más", Icons.Filled.MoreHoriz)
    )
    Rol.ADMINISTRADOR -> listOf(
        BottomNavItem(AppRoutes.INICIO, "Inicio", Icons.Filled.AdminPanelSettings),
        BottomNavItem(AppRoutes.GESTION_GALPONES, "Galpones", Icons.Filled.Warehouse),
        BottomNavItem(AppRoutes.GESTION_USUARIOS, "Usuarios", Icons.Filled.Group),
        BottomNavItem(AppRoutes.GALPONES_REMOTOS, "Servidor", Icons.Filled.Cloud),
        BottomNavItem(AppRoutes.MAS, "Más", Icons.Filled.MoreHoriz)
    )
    null -> emptyList()
}
