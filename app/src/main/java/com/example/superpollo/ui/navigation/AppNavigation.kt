package com.example.superpollo.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.ui.Alignment
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.superpollo.data.model.EstadoGalpon
import com.example.superpollo.data.model.Rol
import com.example.superpollo.domain.PerfilRol
import com.example.superpollo.nativo.Notificador
import com.example.superpollo.nativo.Vibracion
import com.example.superpollo.ui.screen.AlertasScreen
import com.example.superpollo.ui.screen.ConfirmacionScreen
import com.example.superpollo.ui.screen.ContactosScreen
import com.example.superpollo.ui.screen.GalponDetalleScreen
import com.example.superpollo.ui.screen.GalponesRemotosScreen
import com.example.superpollo.ui.screen.GalponesScreen
import com.example.superpollo.ui.screen.HistorialScreen
import com.example.superpollo.ui.screen.IndicadoresScreen
import com.example.superpollo.ui.screen.InicioJefaturaScreen
import com.example.superpollo.ui.screen.InicioOperarioScreen
import com.example.superpollo.ui.screen.InicioSupervisorScreen
import com.example.superpollo.ui.screen.MasScreen
import com.example.superpollo.ui.screen.MedicionScreen
import com.example.superpollo.ui.screen.NotificacionesScreen
import com.example.superpollo.ui.screen.PerfilScreen
import com.example.superpollo.ui.screen.RegistrarAccionScreen
import com.example.superpollo.ui.screen.ReportesScreen
import com.example.superpollo.ui.screen.GalponFormScreen
import com.example.superpollo.ui.screen.GestionGalponesScreen
import com.example.superpollo.ui.screen.GestionUsuariosScreen
import com.example.superpollo.ui.screen.InicioAdministradorScreen
import com.example.superpollo.ui.screen.LoginScreen
import com.example.superpollo.ui.screen.RecuperarScreen
import com.example.superpollo.ui.screen.RegistroScreen
import com.example.superpollo.ui.screen.TareasScreen
import com.example.superpollo.ui.components.TarjetaClima
import com.example.superpollo.ui.theme.visual
import com.example.superpollo.ui.viewmodel.AccionFormViewModel
import com.example.superpollo.ui.viewmodel.AppViewModelProvider
import com.example.superpollo.ui.viewmodel.ClimaViewModel
import com.example.superpollo.ui.viewmodel.ContactosViewModel
import com.example.superpollo.ui.viewmodel.GalponFormViewModel
import com.example.superpollo.ui.viewmodel.GalponesRemotosViewModel
import com.example.superpollo.ui.viewmodel.GestionGalponesViewModel
import com.example.superpollo.ui.viewmodel.GestionUsuariosViewModel
import com.example.superpollo.ui.viewmodel.LoginViewModel
import com.example.superpollo.ui.viewmodel.RecuperarViewModel
import com.example.superpollo.ui.viewmodel.RegistroViewModel
import com.example.superpollo.ui.viewmodel.MainViewModel
import com.example.superpollo.ui.viewmodel.MedicionFormViewModel
import com.example.superpollo.ui.viewmodel.PerfilFormViewModel
import com.example.superpollo.util.formatoDecimal
import kotlinx.coroutines.launch

private fun NavHostController.irATab(ruta: String) {
    navigate(ruta) {
        popUpTo(AppRoutes.INICIO) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val viewModel: MainViewModel = viewModel(factory = AppViewModelProvider.Factory)
    val context = LocalContext.current

    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val resumenes by viewModel.resumenes.collectAsStateWithLifecycle()
    val alertas by viewModel.alertas.collectAsStateWithLifecycle()
    val indicadores by viewModel.indicadores.collectAsStateWithLifecycle()
    val eventos by viewModel.eventos.collectAsStateWithLifecycle()
    val galpones by viewModel.galpones.collectAsStateWithLifecycle()
    val mediciones by viewModel.mediciones.collectAsStateWithLifecycle()
    val acciones by viewModel.acciones.collectAsStateWithLifecycle()
    val fotos by viewModel.fotos.collectAsStateWithLifecycle()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val rutaActual = backStackEntry?.destination?.route
    val rol = uiState.rol
    val perfilRol = rol?.let(PerfilRol::de)
    val pendientes = alertas.count { !it.atendida }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val mostrarMensaje: (String) -> Unit = { texto ->
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(texto)
        }
    }

    fun esTab(ruta: String) = itemsPorRol(rol).any { it.ruta == ruta }
    fun abrir(ruta: String) = if (esTab(ruta)) navController.irATab(ruta) else navController.navigate(ruta)
    fun volver() { navController.popBackStack() }
    fun volverPara(ruta: String): (() -> Unit)? = if (esTab(ruta)) null else ({ volver() })

    // La sesión manda: sin sesión se va al login; al iniciar sesión se entra al inicio del rol.
    LaunchedEffect(rol, rutaActual, uiState.sesionCargada) {
        if (!uiState.sesionCargada || rutaActual == null) return@LaunchedEffect
        if (rol == null && rutaActual !in AppRoutes.SIN_SESION) {
            navController.navigate(AppRoutes.LOGIN) {
                popUpTo(navController.graph.id) { inclusive = true }
                launchSingleTop = true
            }
        } else if (rol != null && rutaActual in AppRoutes.SIN_SESION) {
            navController.navigate(AppRoutes.INICIO) {
                popUpTo(navController.graph.id) { inclusive = true }
                launchSingleTop = true
            }
        }
    }

    LaunchedEffect(rol) {
        if (perfilRol?.recibeAvisos == true) viewModel.iniciarSondeo() else viewModel.detenerSondeo()
    }

    LaunchedEffect(Unit) {
        viewModel.mensajes.collect { mostrarMensaje(it) }
    }

    LaunchedEffect(Unit) {
        viewModel.alertaNueva.collect { alerta ->
            if (viewModel.uiState.value.notificacionesActivas) {
                Notificador.mostrar(
                    context,
                    "${alerta.nombreGalpon}: ${alerta.titulo}",
                    alerta.detalle
                )
                Vibracion.vibrar(context)
            }
        }
    }

    val mostrarBarra = rol != null && rutaActual != null && rutaActual !in AppRoutes.SIN_BARRA

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            AnimatedVisibility(
                visible = mostrarBarra,
                enter = fadeIn(tween(300)) + expandVertically(tween(300)),
                exit = fadeOut(tween(200)) + shrinkVertically(tween(200))
            ) {
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    itemsPorRol(rol).forEach { item ->
                        NavigationBarItem(
                            selected = rutaActual == item.ruta,
                            onClick = { navController.irATab(item.ruta) },
                            icon = { Icon(item.icono, contentDescription = item.etiqueta) },
                            label = { Text(item.etiqueta) }
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        if (!uiState.sesionCargada) {
            // DataStore aún no responde: se evita mostrar el login por un instante.
            Box(Modifier.fillMaxSize().padding(innerPadding), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
            return@Scaffold
        }
        // Se fija una sola vez; los cambios de sesión posteriores los maneja el LaunchedEffect.
        val inicio = remember { if (rol == null) AppRoutes.LOGIN else AppRoutes.INICIO }
        NavHost(
            navController = navController,
            startDestination = inicio,
            modifier = Modifier.padding(innerPadding),
            enterTransition = { fadeIn(tween(300)) + slideInHorizontally(tween(300)) { it / 10 } },
            exitTransition = { fadeOut(tween(200)) },
            popEnterTransition = { fadeIn(tween(300)) },
            popExitTransition = { fadeOut(tween(200)) + slideOutHorizontally(tween(250)) { it / 10 } }
        ) {
            composable(AppRoutes.LOGIN) {
                val loginVm: LoginViewModel = viewModel(factory = AppViewModelProvider.Factory)
                val estado by loginVm.state.collectAsStateWithLifecycle()
                LoginScreen(
                    state = estado,
                    onCorreo = loginVm::onCorreoChange,
                    onPassword = loginVm::onPasswordChange,
                    onIngresar = loginVm::iniciarSesion,
                    onRegistro = { navController.navigate(AppRoutes.REGISTRO) },
                    onRecuperar = { navController.navigate(AppRoutes.RECUPERAR) }
                )
            }

            composable(AppRoutes.REGISTRO) {
                val registroVm: RegistroViewModel = viewModel(factory = AppViewModelProvider.Factory)
                val estado by registroVm.state.collectAsStateWithLifecycle()
                RegistroScreen(
                    state = estado,
                    turnos = registroVm.turnos,
                    onNombre = registroVm::onNombreChange,
                    onCorreo = registroVm::onCorreoChange,
                    onTelefono = registroVm::onTelefonoChange,
                    onTurno = registroVm::onTurnoChange,
                    onPassword = registroVm::onPasswordChange,
                    onConfirmacion = registroVm::onConfirmacionChange,
                    onRegistrar = registroVm::registrar,
                    onBack = { volver() }
                )
            }

            composable(AppRoutes.RECUPERAR) {
                val recuperarVm: RecuperarViewModel = viewModel(factory = AppViewModelProvider.Factory)
                val estado by recuperarVm.state.collectAsStateWithLifecycle()
                RecuperarScreen(
                    state = estado,
                    onCorreo = recuperarVm::onCorreoChange,
                    onCodigo = recuperarVm::onCodigoChange,
                    onPassword = recuperarVm::onPasswordChange,
                    onConfirmacion = recuperarVm::onConfirmacionChange,
                    onSolicitar = recuperarVm::solicitarCodigo,
                    onRestablecer = {
                        recuperarVm.restablecer {
                            mostrarMensaje("Contraseña actualizada. Ya puedes iniciar sesión.")
                            volver()
                        }
                    },
                    onCambiarCorreo = recuperarVm::volverAlPaso1,
                    onBack = { volver() }
                )
            }

            composable(AppRoutes.INICIO) {
                val climaVm: ClimaViewModel = viewModel(factory = AppViewModelProvider.Factory)
                val estadoClima by climaVm.state.collectAsStateWithLifecycle()
                LaunchedEffect(Unit) { if (estadoClima.clima == null) climaVm.cargar() }
                val tarjetaClima: @Composable () -> Unit = { TarjetaClima(estadoClima, onReintentar = climaVm::cargar) }
                when (rol) {
                    Rol.OPERARIO -> InicioOperarioScreen(
                        nombre = uiState.nombreVisible,
                        turno = uiState.perfil.turno,
                        indicadores = indicadores,
                        resumenes = resumenes,
                        pendientes = pendientes,
                        onGalpon = { navController.navigate(AppRoutes.detalle(it)) },
                        onVerAlertas = { abrir(AppRoutes.ALERTAS) },
                        onVerGalpones = { abrir(AppRoutes.GALPONES) },
                        clima = tarjetaClima
                    )
                    Rol.SUPERVISOR -> InicioSupervisorScreen(
                        nombre = uiState.nombreVisible,
                        turno = uiState.perfil.turno,
                        indicadores = indicadores,
                        resumenes = resumenes,
                        alertas = alertas,
                        onAlerta = { navController.navigate(AppRoutes.detalle(it)) },
                        onVerAlertas = { abrir(AppRoutes.ALERTAS) },
                        onVerGalpones = { abrir(AppRoutes.GALPONES) },
                        clima = tarjetaClima
                    )
                    Rol.JEFATURA -> InicioJefaturaScreen(
                        nombre = uiState.nombreVisible,
                        indicadores = indicadores,
                        alertas = alertas,
                        onAlerta = { navController.navigate(AppRoutes.detalle(it)) },
                        onVerAlertas = { abrir(AppRoutes.ALERTAS) },
                        clima = tarjetaClima
                    )
                    Rol.ADMINISTRADOR -> InicioAdministradorScreen(
                        nombre = uiState.nombreVisible,
                        indicadores = indicadores,
                        pendientes = pendientes,
                        onGestionGalpones = { abrir(AppRoutes.GESTION_GALPONES) },
                        onGestionUsuarios = { abrir(AppRoutes.GESTION_USUARIOS) },
                        onVerAlertas = { abrir(AppRoutes.ALERTAS) },
                        clima = tarjetaClima
                    )
                    null -> Unit
                }
            }

            composable(AppRoutes.GALPONES) {
                GalponesScreen(
                    resumenes = resumenes,
                    onGalpon = { navController.navigate(AppRoutes.detalle(it)) },
                    onBack = volverPara(AppRoutes.GALPONES)
                )
            }

            composable(AppRoutes.ALERTAS) {
                AlertasScreen(
                    titulo = perfilRol?.tituloAlertas ?: "Alertas",
                    alertas = alertas,
                    onAlerta = { navController.navigate(AppRoutes.detalle(it)) },
                    onBack = volverPara(AppRoutes.ALERTAS)
                )
            }

            composable(AppRoutes.TAREAS) {
                TareasScreen(
                    alertas = alertas,
                    onCompletar = {
                        viewModel.completarTarea(it)
                        mostrarMensaje("Tarea completada: ${it.nombreGalpon}")
                    },
                    onAbrirGalpon = { navController.navigate(AppRoutes.detalle(it)) }
                )
            }

            composable(AppRoutes.HISTORIAL) {
                HistorialScreen(
                    titulo = if (perfilRol?.soloAccionesEnHistorial == true) "Historial de acciones" else "Historial de eventos",
                    eventos = eventos,
                    galpones = galpones,
                    soloAcciones = perfilRol?.soloAccionesEnHistorial == true,
                    acciones = acciones,
                    autorActual = uiState.autor,
                    onEditarAccion = { accion, comentario ->
                        viewModel.editarAccion(accion, comentario) { error -> mostrarMensaje(error ?: "Comentario actualizado") }
                    },
                    onEliminarAccion = { accion ->
                        viewModel.eliminarAccion(accion) { error -> mostrarMensaje(error ?: "Acción eliminada") }
                    },
                    onBack = volverPara(AppRoutes.HISTORIAL)
                )
            }

            composable(AppRoutes.INDICADORES) {
                IndicadoresScreen(indicadores, resumenes, galpones, mediciones)
            }

            composable(AppRoutes.REPORTES) {
                ReportesScreen(galpones, mediciones, alertas, onBack = { volver() })
            }

            composable(AppRoutes.MAS) {
                MasScreen(
                    onContactos = { navController.navigate(AppRoutes.CONTACTOS) },
                    estado = uiState,
                    onHistorial = { abrir(AppRoutes.HISTORIAL) },
                    onReportes = { navController.navigate(AppRoutes.REPORTES) },
                    onAlertas = { abrir(AppRoutes.ALERTAS) },
                    onGalpones = { abrir(AppRoutes.GALPONES) },
                    onPerfil = { navController.navigate(AppRoutes.PERFIL) },
                    onNotificaciones = { navController.navigate(AppRoutes.NOTIFICACIONES) },
                    onGestionGalpones = { abrir(AppRoutes.GESTION_GALPONES) },
                    onGestionUsuarios = { abrir(AppRoutes.GESTION_USUARIOS) },
                    // Al borrar la sesión, el LaunchedEffect de arriba lleva al login.
                    onCerrarSesion = viewModel::cerrarSesion
                )
            }

            composable(AppRoutes.GESTION_GALPONES) {
                val gestionVm: GestionGalponesViewModel = viewModel(factory = AppViewModelProvider.Factory)
                val estado by gestionVm.state.collectAsStateWithLifecycle()
                LaunchedEffect(Unit) { gestionVm.sincronizar() }
                GestionGalponesScreen(
                    state = estado,
                    onSincronizar = gestionVm::sincronizar,
                    onNuevo = { navController.navigate(AppRoutes.galponForm()) },
                    onEditar = { navController.navigate(AppRoutes.galponForm(it.idGalpon)) },
                    onEliminar = { g -> gestionVm.eliminar(g, mostrarMensaje) },
                    onBack = volverPara(AppRoutes.GESTION_GALPONES)
                )
            }

            composable(
                AppRoutes.GALPON_FORM,
                arguments = listOf(navArgument("id") { type = NavType.IntType; defaultValue = -1 })
            ) { entrada ->
                val id = entrada.arguments?.getInt("id")?.takeIf { it > 0 }
                val formulario: GalponFormViewModel = viewModel(factory = AppViewModelProvider.Factory)
                val estado by formulario.state.collectAsStateWithLifecycle()
                LaunchedEffect(id) { formulario.cargar(galpones.firstOrNull { it.idGalpon == id }) }
                GalponFormScreen(
                    state = estado,
                    onNombre = formulario::onNombreChange,
                    onSector = formulario::onSectorChange,
                    onEdad = formulario::onEdadChange,
                    onGuardar = {
                        formulario.guardar { g ->
                            mostrarMensaje(if (id == null) "${g.nomGalpon} creado" else "${g.nomGalpon} actualizado")
                            navController.popBackStack()
                        }
                    },
                    onBack = { volver() }
                )
            }

            composable(AppRoutes.GESTION_USUARIOS) {
                val usuariosVm: GestionUsuariosViewModel = viewModel(factory = AppViewModelProvider.Factory)
                val estado by usuariosVm.state.collectAsStateWithLifecycle()
                LaunchedEffect(Unit) { usuariosVm.cargar() }
                GestionUsuariosScreen(
                    state = estado,
                    idUsuarioActual = uiState.idUsuario,
                    onReintentar = usuariosVm::cargar,
                    onCambiarRol = { u, r -> usuariosVm.cambiarRol(u, r, mostrarMensaje) },
                    onEliminar = { u -> usuariosVm.eliminar(u, mostrarMensaje) },
                    onBack = volverPara(AppRoutes.GESTION_USUARIOS)
                )
            }

            composable(AppRoutes.GALPONES_REMOTOS) {
                val remotoVm: GalponesRemotosViewModel = viewModel(factory = AppViewModelProvider.Factory)
                val estadoRemoto by remotoVm.uiState.collectAsStateWithLifecycle()

                LaunchedEffect(Unit) { remotoVm.actualizar() }

                GalponesRemotosScreen(
                    state = estadoRemoto,
                    onReintentar = remotoVm::actualizar
                )
            }

            composable(
                AppRoutes.DETALLE,
                arguments = listOf(navArgument("id") { type = NavType.IntType })
            ) { entrada ->
                val id = entrada.arguments?.getInt("id") ?: 0
                GalponDetalleScreen(
                    resumen = resumenes.firstOrNull { it.idGalpon == id },
                    mediciones = mediciones.filter { it.idGalpon == id },
                    rutaFoto = fotos[id],
                    rol = rol,
                    onBack = { volver() },
                    onRegistrarAccion = { navController.navigate(AppRoutes.registrar(id)) },
                    onRegistrarMedicion = { navController.navigate(AppRoutes.medicion(id)) },
                    onHistorial = { abrir(AppRoutes.HISTORIAL) },
                    onFotoTomada = { viewModel.guardarFoto(id, it) },
                    mostrarMensaje = mostrarMensaje
                )
            }

            composable(
                AppRoutes.REGISTRAR,
                arguments = listOf(navArgument("id") { type = NavType.IntType })
            ) { entrada ->
                val id = entrada.arguments?.getInt("id") ?: 0
                val formulario: AccionFormViewModel = viewModel(factory = AppViewModelProvider.Factory)
                val estado by formulario.state.collectAsStateWithLifecycle()
                RegistrarAccionScreen(
                    galpon = resumenes.firstOrNull { it.idGalpon == id },
                    state = estado,
                    onTipo = formulario::onTipoChange,
                    onComentario = formulario::onComentarioChange,
                    onConfirmar = {
                        formulario.confirmar(id, uiState.autor, rol) { accion ->
                            viewModel.sincronizarAccion(accion)
                            navController.navigate(AppRoutes.confirmacion(accion.id)) {
                                popUpTo(AppRoutes.REGISTRAR) { inclusive = true }
                            }
                        }
                    },
                    onCancelar = { volver() }
                )
            }

            composable(
                AppRoutes.CONFIRMACION,
                arguments = listOf(navArgument("id") { type = NavType.LongType })
            ) { entrada ->
                val id = entrada.arguments?.getLong("id") ?: 0L
                val accion = acciones.firstOrNull { it.id == id }
                ConfirmacionScreen(
                    accion = accion,
                    galpon = accion?.let { a -> galpones.firstOrNull { it.idGalpon == a.idGalpon } },
                    onVolver = { navController.popBackStack(AppRoutes.INICIO, inclusive = false) }
                )
            }

            composable(
                AppRoutes.MEDICION,
                arguments = listOf(navArgument("id") { type = NavType.IntType })
            ) { entrada ->
                val id = entrada.arguments?.getInt("id") ?: 0
                val formulario: MedicionFormViewModel = viewModel(factory = AppViewModelProvider.Factory)
                val estado by formulario.state.collectAsStateWithLifecycle()
                MedicionScreen(
                    galpon = resumenes.firstOrNull { it.idGalpon == id },
                    state = estado,
                    onTemperatura = formulario::onTemperaturaChange,
                    onHumedad = formulario::onHumedadChange,
                    onGuardar = {
                        formulario.guardar(id) { r ->
                            if (r.estado == EstadoGalpon.CRITICO && uiState.notificacionesActivas) {
                                Notificador.mostrar(
                                    context,
                                    "${r.nombreGalpon} en estado crítico",
                                    "Medición de ${formatoDecimal(r.temperatura)} °C y ${formatoDecimal(r.humedad)} % fuera de rango."
                                )
                                Vibracion.vibrar(context)
                            }
                            mostrarMensaje("Medición guardada · ${r.nombreGalpon}: ${r.estado.visual().etiqueta}")
                            viewModel.publicarAlertas(r.alertas)
                            navController.popBackStack()
                        }
                    },
                    onBack = { volver() }
                )
            }

            composable(AppRoutes.PERFIL) {
                val formulario: PerfilFormViewModel = viewModel(factory = AppViewModelProvider.Factory)
                val estado by formulario.state.collectAsStateWithLifecycle()
                PerfilScreen(
                    state = estado,
                    turnos = formulario.turnos,
                    onNombre = formulario::onNombreChange,
                    onCorreo = formulario::onCorreoChange,
                    onTelefono = formulario::onTelefonoChange,
                    onTurno = formulario::onTurnoChange,
                    onGuardar = {
                        formulario.guardar {
                            mostrarMensaje("Perfil guardado")
                            navController.popBackStack()
                        }
                    },
                    onBack = { volver() }
                )
            }

            composable(AppRoutes.NOTIFICACIONES) {
                NotificacionesScreen(
                    activas = uiState.notificacionesActivas,
                    onCambiar = viewModel::setNotificaciones,
                    mostrarMensaje = mostrarMensaje,
                    onBack = { volver() }
                )
            }

            composable(AppRoutes.CONTACTOS) {
                val contactosVm: ContactosViewModel = viewModel(factory = AppViewModelProvider.Factory)
                val estadoContactos by contactosVm.uiState.collectAsStateWithLifecycle()

                LaunchedEffect(Unit) { contactosVm.cargar() }

                ContactosScreen(
                    state = estadoContactos,
                    onReintentar = contactosVm::cargar,
                    onBack = { volver() }
                )
            }
        }
    }
}
