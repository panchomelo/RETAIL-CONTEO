package cl.rinconsur.conteoaccesos.navegations

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Dashboard
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import cl.rinconsur.conteoaccesos.view.ui.AcompanantesScreen
import cl.rinconsur.conteoaccesos.view.ui.DashboardScreen
import cl.rinconsur.conteoaccesos.view.ui.DetalleAccesoScreen
import cl.rinconsur.conteoaccesos.view.ui.EditarUsuarioScreen
import cl.rinconsur.conteoaccesos.view.ui.HistorialScreen
import cl.rinconsur.conteoaccesos.view.ui.LoginScreen
import cl.rinconsur.conteoaccesos.view.ui.PerfilScreen
import cl.rinconsur.conteoaccesos.view.ui.PersonalScreen
import cl.rinconsur.conteoaccesos.view.ui.RegistroIngresoScreen
import cl.rinconsur.conteoaccesos.view.ui.RegistroPersonalScreen
import cl.rinconsur.conteoaccesos.view.ui.SelfieScreen
import cl.rinconsur.conteoaccesos.view.ui.SplashScreen
import cl.rinconsur.conteoaccesos.view.utils.navEnterTransition
import cl.rinconsur.conteoaccesos.view.utils.navExitTransition
import cl.rinconsur.conteoaccesos.view.utils.navPopEnterTransition
import cl.rinconsur.conteoaccesos.view.utils.navPopExitTransition
import cl.rinconsur.conteoaccesos.viewmodels.DashboardViewModel
import cl.rinconsur.conteoaccesos.viewmodels.DetalleAccesoViewModel
import cl.rinconsur.conteoaccesos.viewmodels.HistorialViewModel
import cl.rinconsur.conteoaccesos.viewmodels.IngresoViewModel
import cl.rinconsur.conteoaccesos.viewmodels.LoginViewModel
import cl.rinconsur.conteoaccesos.viewmodels.UserViewModel

object Routes {
    const val SPLASH = "splash"
    const val LOGIN = "login"
    const val REGISTRO_PERSONAL = "registro_personal"
    const val SELFIE = "selfie"

    const val DASHBOARD = "dashboard"
    const val HISTORIAL = "historial"
    const val PERFIL = "perfil"
    const val PERSONAL = "personal"
    const val ACOMPANANTES = "acompanantes"

    const val REGISTRO_INGRESO = "registro_ingreso/{id}"
    fun registroIngreso(id: Int = 0) = "registro_ingreso/$id"

    const val DETALLE_ACCESO = "detalle_acceso/{id}"
    fun detalleAcceso(id: Int) = "detalle_acceso/$id"

    const val EDITAR_USUARIO = "editar_usuario/{id}"
    fun editarUsuario(id: Int) = "editar_usuario/$id"
}

private data class ItemMenu(
    val route: String,
    val etiqueta: String,
    val icono: ImageVector
)

private val menuItems = listOf(
    ItemMenu(Routes.DASHBOARD, "Resumen", Icons.Default.Dashboard),
    ItemMenu(Routes.HISTORIAL, "Historial", Icons.Default.History),
    ItemMenu(Routes.PERFIL, "Perfil", Icons.Default.Person)
)

private val rutasConBarraInferior = menuItems.map { it.route }.toSet()

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation(
    loginViewModel: LoginViewModel,
    userViewModel: UserViewModel,
    ingresoViewModel: IngresoViewModel,
    historialViewModel: HistorialViewModel,
    dashboardViewModel: DashboardViewModel,
    detalleAccesoViewModel: DetalleAccesoViewModel
) {
    // Controlador de la navegacion
    val navController = rememberNavController()
    val loginState by loginViewModel.uiState.collectAsStateWithLifecycle()
    val usuarioActual = loginState.loggedUser
    val esSupervisor = loginState.rolNombre == "Supervisor"

    val currentEntry by navController.currentBackStackEntryAsState()
    val currentRoute = currentEntry?.destination?.route

    val snackbarHostState = remember { SnackbarHostState() }
    val ultimoGuardado by ingresoViewModel.ultimoGuardado.collectAsStateWithLifecycle()

    val ocultarChrome = currentRoute == null ||
        currentRoute == Routes.SPLASH ||
        currentRoute == Routes.LOGIN ||
        currentRoute == Routes.SELFIE

    LaunchedEffect(ultimoGuardado, currentRoute) {
        val accesoId = ultimoGuardado ?: return@LaunchedEffect
        when {
            currentRoute == Routes.DASHBOARD -> {
                val resultado = snackbarHostState.showSnackbar(
                    message = "Registro guardado · Acceso $accesoId",
                    actionLabel = "Ver",
                    duration = SnackbarDuration.Short
                )
                ingresoViewModel.clearUltimoGuardado()
                if (resultado == SnackbarResult.ActionPerformed) {
                    historialViewModel.filtrarPorAcceso(accesoId)
                    navController.navigate(Routes.HISTORIAL) {
                        popUpTo(Routes.DASHBOARD)
                        launchSingleTop = true
                    }
                }
            }
            currentRoute != Routes.REGISTRO_INGRESO && currentRoute != Routes.ACOMPANANTES -> {
                ingresoViewModel.clearUltimoGuardado()
            }
        }
    }

    Scaffold(
        topBar = {
            if (!ocultarChrome) {
                TopAppBar(
                    title = { Text(tituloDe(currentRoute, currentEntry)) },
                    navigationIcon = {
                        if (currentRoute !in rutasConBarraInferior) {
                            IconButton(onClick = { navController.popBackStack() }) {
                                Icon(
                                    Icons.AutoMirrored.Filled.ArrowBack,
                                    contentDescription = "Volver"
                                )
                            }
                        }
                    },
                    actions = {
                        if (currentRoute == Routes.DASHBOARD) {
                            IconButton(
                                onClick = {
                                    navController.navigate(Routes.PERFIL) {
                                        popUpTo(Routes.DASHBOARD)
                                        launchSingleTop = true
                                    }
                                }
                            ) {
                                Icon(Icons.Default.Settings, contentDescription = "Mi perfil")
                            }
                        }
                    }
                )
            }
        },
        bottomBar = {
            if (currentRoute in rutasConBarraInferior) {
                BottomBar(
                    route = currentRoute,
                    onNavigate = { destino ->
                        navController.navigate(destino) {
                            popUpTo(Routes.DASHBOARD) { saveState = false }
                            launchSingleTop = true
                        }
                    }
                )
            }
        },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.SPLASH,
            modifier = Modifier.padding(
                if (ocultarChrome) PaddingValues(0.dp) else innerPadding
            ),
            enterTransition = navEnterTransition,
            exitTransition = navExitTransition,
            popEnterTransition = navPopEnterTransition,
            popExitTransition = navPopExitTransition
        ) {
            composable(Routes.SPLASH) {
                SplashScreen(
                    onFinished = {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.SPLASH) { inclusive = true }
                        }
                    }
                )
            }

            composable(Routes.LOGIN) {
                LoginScreen(
                    viewModel = loginViewModel,
                    onLoginSuccess = {
                        navController.navigate(Routes.DASHBOARD) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    },
                    onCrearCuenta = {
                        userViewModel.limpiarSelfie()
                        userViewModel.clearMessage()
                        navController.navigate(Routes.REGISTRO_PERSONAL)
                    }
                )
            }

            composable(Routes.REGISTRO_PERSONAL) {
                RegistroPersonalScreen(
                    viewModel = userViewModel,
                    esSupervisor = esSupervisor,
                    onTakeSelfie = { navController.navigate(Routes.SELFIE) },
                    onDone = { navController.popBackStack() }
                )
            }

            composable(Routes.SELFIE) {
                SelfieScreen(
                    onCaptured = { uri ->
                        userViewModel.setSelfie(uri)
                        navController.popBackStack()
                    },
                    onClose = { navController.popBackStack() }
                )
            }

            composable(Routes.DASHBOARD) {
                val user = usuarioActual
                if (user == null) {
                    LaunchedEffect(Unit) { navController.irALogin() }
                } else {
                    DashboardScreen(
                        viewModel = dashboardViewModel,
                        onAdd = {
                            ingresoViewModel.reset()
                            navController.navigate(Routes.registroIngreso(0))
                        },
                        onAccessClick = { id ->
                            navController.navigate(Routes.detalleAcceso(id))
                        }
                    )
                }
            }

            composable(
                route = Routes.REGISTRO_INGRESO,
                arguments = listOf(
                    navArgument("id") {
                        type = NavType.IntType
                        defaultValue = 0
                    }
                )
            ) { entry ->
                val id = entry.arguments?.getInt("id") ?: 0
                val user = usuarioActual
                when {
                    user == null -> LaunchedEffect(Unit) { navController.irALogin() }
                    id > 0 && !esSupervisor -> LaunchedEffect(Unit) { navController.popBackStack() }
                    else -> RegistroIngresoScreen(
                        viewModel = ingresoViewModel,
                        registroId = id,
                        usuario = user,
                        onSaved = { navController.popBackStack() },
                        onCancel = { navController.popBackStack() },
                        onAcompanantes = { navController.navigate(Routes.ACOMPANANTES) }
                    )
                }
            }

            composable(Routes.ACOMPANANTES) {
                val user = usuarioActual
                if (user == null) {
                    LaunchedEffect(Unit) { navController.irALogin() }
                } else {
                    AcompanantesScreen(
                        viewModel = ingresoViewModel,
                        usuario = user,
                        onDone = {
                            navController.popBackStack(Routes.DASHBOARD, inclusive = false)
                        }
                    )
                }
            }

            composable(Routes.HISTORIAL) {
                val user = usuarioActual
                if (user == null) {
                    LaunchedEffect(Unit) { navController.irALogin() }
                } else {
                    HistorialScreen(
                        viewModel = historialViewModel,
                        esSupervisor = esSupervisor,
                        onAdd = {
                            ingresoViewModel.reset()
                            navController.navigate(Routes.registroIngreso(0))
                        },
                        onEdit = { id ->
                            navController.navigate(Routes.registroIngreso(id))
                        }
                    )
                }
            }

            composable(
                route = Routes.DETALLE_ACCESO,
                arguments = listOf(
                    navArgument("id") {
                        type = NavType.IntType
                        defaultValue = 1
                    }
                )
            ) { entry ->
                val user = usuarioActual
                if (user == null) {
                    LaunchedEffect(Unit) { navController.irALogin() }
                } else {
                    DetalleAccesoScreen(
                        viewModel = detalleAccesoViewModel,
                        accesoId = entry.arguments?.getInt("id") ?: 1
                    )
                }
            }

            composable(Routes.PERFIL) {
                val user = usuarioActual
                if (user == null) {
                    LaunchedEffect(Unit) { navController.irALogin() }
                } else {
                    PerfilScreen(
                        usuario = user,
                        rolNombre = loginState.rolNombre,
                        esSupervisor = esSupervisor,
                        onGestionarPersonal = { navController.navigate(Routes.PERSONAL) },
                        onLogout = {
                            loginViewModel.logout()
                            navController.navigate(Routes.LOGIN) {
                                popUpTo(navController.graph.id) { inclusive = true }
                            }
                        }
                    )
                }
            }

            composable(Routes.PERSONAL) {
                val user = usuarioActual
                if (user == null) {
                    LaunchedEffect(Unit) { navController.irALogin() }
                } else if (!esSupervisor) {
                    LaunchedEffect(Unit) { navController.popBackStack() }
                } else {
                    PersonalScreen(
                        viewModel = userViewModel,
                        currentUserId = user.id,
                        onAdd = {
                            userViewModel.limpiarSelfie()
                            userViewModel.clearMessage()
                            navController.navigate(Routes.REGISTRO_PERSONAL)
                        },
                        onEdit = { id -> navController.navigate(Routes.editarUsuario(id)) }
                    )
                }
            }

            composable(
                route = Routes.EDITAR_USUARIO,
                arguments = listOf(
                    navArgument("id") {
                        type = NavType.IntType
                        defaultValue = 0
                    }
                )
            ) { entry ->
                val user = usuarioActual
                val id = entry.arguments?.getInt("id") ?: 0
                when {
                    user == null -> LaunchedEffect(Unit) { navController.irALogin() }
                    !esSupervisor -> LaunchedEffect(Unit) { navController.popBackStack() }
                    else -> EditarUsuarioScreen(
                        viewModel = userViewModel,
                        userId = id,
                        currentUserId = user.id,
                        onSaved = { guardado ->
                            if (guardado.id == user.id) {
                                val rol = userViewModel.roles.value
                                    .firstOrNull { it.id == guardado.rolId }?.rol
                                    ?: "Operador"
                                loginViewModel.actualizarSesion(guardado, rol)
                            }
                            navController.popBackStack()
                        },
                        onDeleted = { navController.popBackStack() }
                    )
                }
            }
        }
    }
}

@Composable
private fun BottomBar(route: String?, onNavigate: (String) -> Unit) {
    NavigationBar {
        menuItems.forEach { item ->
            NavigationBarItem(
                selected = route == item.route,
                onClick = {
                    if (route != item.route) onNavigate(item.route)
                },
                icon = { Icon(item.icono, contentDescription = item.etiqueta) },
                label = { Text(item.etiqueta) }
            )
        }
    }
}

private fun tituloDe(route: String?, entry: NavBackStackEntry?): String = when (route) {
    Routes.REGISTRO_PERSONAL -> "Registro de personal"
    Routes.DASHBOARD -> "Rincón Sur"
    Routes.REGISTRO_INGRESO ->
        if ((entry?.arguments?.getInt("id") ?: 0) > 0) "Editar registro" else "Registrar ingreso"
    Routes.ACOMPANANTES -> "Acompañantes"
    Routes.HISTORIAL -> "Historial"
    Routes.DETALLE_ACCESO -> "Acceso ${entry?.arguments?.getInt("id") ?: ""}"
    Routes.PERFIL -> "Mi perfil"
    Routes.PERSONAL -> "Personal"
    Routes.EDITAR_USUARIO -> "Editar usuario"
    else -> "Rincón Sur"
}

private fun androidx.navigation.NavHostController.irALogin() {
    navigate(Routes.LOGIN) {
        popUpTo(graph.id) { inclusive = true }
    }
}
