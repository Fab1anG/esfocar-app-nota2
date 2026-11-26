package cl.esfocar.app.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import cl.esfocar.app.ui.auth.LoginScreen
import cl.esfocar.app.ui.auth.LogoutScreen
import cl.esfocar.app.ui.auth.RegisterScreen
import cl.esfocar.app.ui.auth.SessionViewModel
import cl.esfocar.app.ui.documents.DocumentViewerScreen
import cl.esfocar.app.ui.documents.DocumentsScreen
import cl.esfocar.app.ui.home.HomeScreen
import cl.esfocar.app.ui.home.ProfileScreen
import cl.esfocar.app.ui.navigation.Routes
import kotlinx.coroutines.launch
import cl.esfocar.app.ui.asignaturas.AsignaturasScreen
import cl.esfocar.app.ui.contenido.ContenidoScreen
import cl.esfocar.app.ui.trivia.TriviaScreen
import cl.esfocar.app.ui.caso.CasoScreen
private data class TopLevelDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private val topLevelDestinations = listOf(
    TopLevelDestination(Routes.HOME, "Inicio", Icons.Default.Home),
    TopLevelDestination(Routes.ASIGNATURAS, "Asignaturas", Icons.Default.Description),
    TopLevelDestination(Routes.DOCUMENTS, "Documentos", Icons.Default.Description),
    TopLevelDestination(Routes.PROFILE, "Perfil", Icons.Default.Person)
)

private val authRoutes = setOf(Routes.LOGIN, Routes.REGISTER)
private val drawerRoutes = topLevelDestinations.map { it.route }.toSet()

private fun NavController.navigateTopLevel(route: String) {
    navigate(route) {
        popUpTo(Routes.HOME) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

/** Raíz de la app: menú lateral + barra superior + barra inferior + NavHost. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EsfocarAppRoot() {
    val navController = rememberNavController()
    val sessionViewModel: SessionViewModel = viewModel(factory = AppViewModelProvider.Factory)
    val userId by sessionViewModel.userId.collectAsStateWithLifecycle()
    val user by sessionViewModel.currentUser.collectAsStateWithLifecycle()

    val backStackEntry by navController.currentBackStackEntryAsState()
    val route = backStackEntry?.destination?.route

    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    // La pantalla inicial depende de si ya había una sesión guardada
    val startDestination = remember { if (userId != null) Routes.HOME else Routes.LOGIN }

    // Navegación guiada por la sesión: login/registro -> Home, logout -> Login
    LaunchedEffect(userId) {
        val current = navController.currentDestination?.route
        if (userId != null && current in authRoutes) {
            navController.navigate(Routes.HOME) { popUpTo(0) { inclusive = true } }
        } else if (userId == null && current != null && current !in authRoutes) {
            navController.navigate(Routes.LOGIN) { popUpTo(0) { inclusive = true } }
        }
    }

    val isViewer = route?.startsWith("viewer") == true
    val isContenido = route == Routes.CONTENIDO
    val isTrivia = route == Routes.TRIVIA
    val isCaso = route == Routes.CASO

    val showTopBar = route in drawerRoutes ||
            route == Routes.LOGOUT || isViewer ||
            isContenido || isTrivia || isCaso

    val showBottomBar = route in drawerRoutes

    val title = when {
        route == Routes.HOME -> "ESFOCAR"
        route == Routes.ASIGNATURAS -> "Asignaturas"
        route == Routes.DOCUMENTS -> "Documentos"
        route == Routes.PROFILE -> "Mi perfil"
        route == Routes.LOGOUT -> "Cerrar sesión"
        isViewer -> "Documento"
        isContenido -> "Contenido"
        isTrivia -> "Trivia"
        isCaso -> "Caso práctico"
        else -> "ESFOCAR"
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = route in drawerRoutes,
        drawerContent = {
            ModalDrawerSheet {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 24.dp, vertical = 28.dp)
                ) {
                    Text(
                        text = user?.nombre ?: "ESFOCAR",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = user?.email.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                HorizontalDivider()
                Spacer(Modifier.height(8.dp))
                topLevelDestinations.forEach { destination ->
                    NavigationDrawerItem(
                        label = { Text(destination.label) },
                        icon = { Icon(destination.icon, contentDescription = null) },
                        selected = route == destination.route,
                        onClick = {
                            scope.launch { drawerState.close() }
                            navController.navigateTopLevel(destination.route)
                        },
                        modifier = Modifier.padding(horizontal = 12.dp)
                    )
                }
                HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                NavigationDrawerItem(
                    label = { Text("Cerrar sesión") },
                    icon = { Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = null) },
                    selected = route == Routes.LOGOUT,
                    onClick = {
                        scope.launch { drawerState.close() }
                        navController.navigate(Routes.LOGOUT) { launchSingleTop = true }
                    },
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
            }
        }
    ) {
        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                AnimatedVisibility(
                    visible = showTopBar,
                    enter = slideInVertically(tween(300)) { -it } + fadeIn(),
                    exit = slideOutVertically(tween(250)) { -it } + fadeOut()
                ) {
                    CenterAlignedTopAppBar(
                        title = { Text(title) },
                        navigationIcon = {
                            if (route in drawerRoutes) {
                                IconButton(onClick = { scope.launch { drawerState.open() } }) {
                                    Icon(Icons.Default.Menu, contentDescription = "Abrir menú")
                                }
                            } else {
                                IconButton(onClick = { navController.popBackStack() }) {
                                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Volver")
                                }
                            }
                        },
                        actions = {
                            if (route in drawerRoutes) {
                                IconButton(onClick = {
                                    navController.navigate(Routes.LOGOUT) { launchSingleTop = true }
                                }) {
                                    Icon(
                                        Icons.AutoMirrored.Filled.ExitToApp,
                                        contentDescription = "Cerrar sesión"
                                    )
                                }
                            }
                        },
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            titleContentColor = MaterialTheme.colorScheme.onPrimary,
                            navigationIconContentColor = MaterialTheme.colorScheme.onPrimary,
                            actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    )
                }
            },
            bottomBar = {
                AnimatedVisibility(
                    visible = showBottomBar,
                    enter = slideInVertically(tween(300)) { it } + fadeIn(),
                    exit = slideOutVertically(tween(250)) { it } + fadeOut()
                ) {
                    NavigationBar {
                        topLevelDestinations.forEach { destination ->
                            NavigationBarItem(
                                selected = route == destination.route,
                                onClick = { navController.navigateTopLevel(destination.route) },
                                icon = { Icon(destination.icon, contentDescription = null) },
                                label = { Text(destination.label) }
                            )
                        }
                    }
                }
            }
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = startDestination,
                modifier = Modifier.padding(innerPadding),
                enterTransition = { fadeIn(tween(300)) + slideInHorizontally(tween(300)) { it / 12 } },
                exitTransition = { fadeOut(tween(200)) },
                popEnterTransition = { fadeIn(tween(300)) },
                popExitTransition = { fadeOut(tween(200)) }
            ) {
                composable(Routes.LOGIN) {
                    LoginScreen(onGoToRegister = { navController.navigate(Routes.REGISTER) })
                }
                composable(Routes.REGISTER) {
                    RegisterScreen(onBack = { navController.popBackStack() })
                }
                composable(Routes.HOME) {
                    HomeScreen(
                        userName = user?.nombre,
                        onGoToDocuments = { navController.navigateTopLevel(Routes.DOCUMENTS) }
                    )
                }
                composable(Routes.ASIGNATURAS) {
                    AsignaturasScreen(
                        onUnidadClick = { unidadId ->
                            navController.navigate(Routes.contenido(unidadId))
                        }
                    )
                }
                composable(
                    route = Routes.CONTENIDO,
                    arguments = listOf(
                        navArgument(Routes.CONTENIDO_ARG) {
                            type = NavType.IntType
                        }
                    )
                ) { entry ->
                    val unidadId = entry.arguments?.getInt(Routes.CONTENIDO_ARG) ?: 0

                    ContenidoScreen(
                        unidadId = unidadId,
                        onPracticar = {
                            navController.navigate(Routes.trivia(unidadId))
                        },
                        onCasoClick = { casoId ->
                            navController.navigate(Routes.caso(casoId))
                        }
                    )
                }
                composable(
                    route = Routes.TRIVIA,
                    arguments = listOf(
                        navArgument(Routes.CONTENIDO_ARG) {
                            type = NavType.IntType
                        }
                    )
                ) { entry ->
                    val unidadId = entry.arguments?.getInt(Routes.CONTENIDO_ARG) ?: 0

                    TriviaScreen(unidadId = unidadId)
                }
                composable(
                    route = Routes.CASO,
                    arguments = listOf(
                        navArgument(Routes.CASO_ARG) {
                            type = NavType.IntType
                        }
                    )
                ) { entry ->
                    val casoId = entry.arguments?.getInt(Routes.CASO_ARG) ?: 0

                    CasoScreen(casoId = casoId)
                }
                composable(Routes.DOCUMENTS) {
                    DocumentsScreen(
                        snackbarHostState = snackbarHostState,
                        onOpen = { id -> navController.navigate(Routes.viewer(id)) }
                    )
                }
                composable(Routes.PROFILE) {
                    ProfileScreen(
                        user = user,
                        onLogout = { navController.navigate(Routes.LOGOUT) { launchSingleTop = true } }
                    )
                }
                composable(Routes.LOGOUT) {
                    LogoutScreen(
                        onCancel = { navController.popBackStack() },
                        onConfirm = { sessionViewModel.logout() }
                    )
                }
                composable(
                    route = Routes.VIEWER,
                    arguments = listOf(navArgument(Routes.VIEWER_ARG) { type = NavType.LongType })
                ) { entry ->
                    DocumentViewerScreen(
                        documentId = entry.arguments?.getLong(Routes.VIEWER_ARG) ?: 0L,
                        snackbarHostState = snackbarHostState
                    )
                }
            }
        }
    }
}
