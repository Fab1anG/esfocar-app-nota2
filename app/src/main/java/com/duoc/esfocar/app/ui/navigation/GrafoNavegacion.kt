package com.duoc.esfocar.app.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.Home
import androidx.compose.runtime.Composable
import androidx.navigation.NavController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.duoc.esfocar.app.data.repository.ModoPractica
import com.duoc.esfocar.app.ui.screens.ajustes.AjustesScreen
import com.duoc.esfocar.app.ui.screens.asignaturas.AsignaturasScreen
import com.duoc.esfocar.app.ui.screens.asistente.AsistenteScreen
import com.duoc.esfocar.app.ui.screens.buscar.BuscarScreen
import com.duoc.esfocar.app.ui.screens.caso.CasoScreen
import com.duoc.esfocar.app.ui.screens.contenido.ContenidoScreen
import com.duoc.esfocar.app.ui.screens.favoritos.FavoritosScreen
import com.duoc.esfocar.app.ui.screens.home.HomeScreen
import com.duoc.esfocar.app.ui.screens.practicar.PracticarScreen
import com.duoc.esfocar.app.ui.screens.progreso.ProgresoScreen
import com.duoc.esfocar.app.ui.screens.simulacro.SimulacroScreen
import com.duoc.esfocar.app.ui.screens.trivia.TriviaScreen

/** Grafo de rutas de la app: transiciones y destinos. */
@Composable
internal fun EsfocarNavHost(navController: NavController) {
    val nav = navController as androidx.navigation.NavHostController
    NavHost(
        navController = nav,
        startDestination = Screen.Home.route,
        // Entre pestañas: fundido (son "lugares" del mismo nivel). Hacia un detalle: desliza
        // lateralmente, para que se sienta que se entra en algo y que se puede volver.
        enterTransition = {
            if (targetState.destination.route.esTab()) fadeIn(tween(240, delayMillis = 60))
            else slideInHorizontally(tween(320)) { it / 5 } + fadeIn(tween(260))
        },
        exitTransition = {
            if (targetState.destination.route.esTab()) fadeOut(tween(120))
            else slideOutHorizontally(tween(320)) { -it / 8 } + fadeOut(tween(200))
        },
        popEnterTransition = {
            if (targetState.destination.route.esTab()) fadeIn(tween(240, delayMillis = 60))
            else slideInHorizontally(tween(320)) { -it / 8 } + fadeIn(tween(260))
        },
        popExitTransition = {
            slideOutHorizontally(tween(300)) { it / 5 } + fadeOut(tween(220))
        }
    ) {
        composable(Screen.Home.route) {
            HomeScreen(
                onAsignaturas = { nav.navigateToTab(Screen.Asignaturas.route) },
                onPracticar = { nav.navigateToTab(Screen.Practicar.route) },
                onProgreso = { nav.navigateToTab(Screen.Progreso.route) },
                onAsistente = { nav.navigate(Screen.Asistente.route) { launchSingleTop = true } },
                onRepasarFalladas = { nav.navigate(Screen.Trivia.create(modo = ModoPractica.Falladas)) },
                onRepasoDelDia = { nav.navigate(Screen.Trivia.create(modo = ModoPractica.Espaciado)) },
                onFavoritos = { nav.navigate(Screen.Favoritos.route) },
                onBuscar = { nav.navigate(Screen.Buscar.route) },
                onAjustes = { nav.navigate(Screen.Ajustes.route) }
            )
        }

        composable(Screen.Asignaturas.route) {
            AsignaturasScreen(
                onUnidadClick = { unidadId -> nav.navigate(Screen.Contenido.create(unidadId)) }
            )
        }

        composable(Screen.Practicar.route) {
            PracticarScreen(
                onIniciar = { modo, dificultad -> nav.navigate(Screen.Trivia.create(modo = modo, dificultad = dificultad)) },
                onSimulacro = { asignaturaId -> nav.navigate(Screen.Simulacro.create(asignaturaId)) }
            )
        }

        composable(Screen.Ajustes.route) { AjustesScreen(onBack = { nav.popBackStack() }) }

        composable(Screen.Buscar.route) {
            BuscarScreen(
                onBack = { nav.popBackStack() },
                onAbrirUnidad = { unidadId -> nav.navigate(Screen.Contenido.create(unidadId)) }
            )
        }

        composable(Screen.Favoritos.route) {
            FavoritosScreen(
                onBack = { nav.popBackStack() },
                onAbrirUnidad = { unidadId -> nav.navigate(Screen.Contenido.create(unidadId)) },
                onExplorar = { nav.navigateToTab(Screen.Asignaturas.route) }
            )
        }

        composable(
            route = Screen.Simulacro.route,
            arguments = listOf(
                navArgument(Screen.Simulacro.ARG_ASIGNATURA) {
                    type = NavType.IntType
                    defaultValue = 0
                }
            )
        ) { entry ->
            SimulacroScreen(
                asignaturaId = entry.arguments?.getInt(Screen.Simulacro.ARG_ASIGNATURA) ?: 0,
                onBack = { nav.popBackStack() }
            )
        }

        composable(Screen.Progreso.route) {
            ProgresoScreen(onEstudiarUnidad = { nav.navigate(Screen.Contenido.create(it)) })
        }

        composable(Screen.Asistente.route) {
            AsistenteScreen(
                onBack = { nav.popBackStack() },
                onAbrirUnidad = { unidadId -> nav.navigate(Screen.Contenido.create(unidadId)) },
                onVerProgreso = { nav.navigateToTab(Screen.Progreso.route) },
                onRepasarFalladas = { nav.navigate(Screen.Trivia.create(modo = ModoPractica.Falladas)) }
            )
        }

        composable(
            route = Screen.Contenido.route,
            arguments = listOf(
                navArgument(Screen.Contenido.ARG_UNIDAD_ID) { type = NavType.IntType }
            )
        ) { entry ->
            val unidadId = entry.arguments?.getInt(Screen.Contenido.ARG_UNIDAD_ID) ?: 1
            ContenidoScreen(
                unidadId = unidadId,
                onBack = { nav.popBackStack() },
                onPracticar = { nav.navigate(Screen.Trivia.create(unidadId)) },
                onAnalizarCaso = { casoId -> nav.navigate(Screen.Caso.create(casoId)) }
            )
        }

        composable(
            route = Screen.Trivia.route,
            arguments = listOf(
                navArgument(Screen.Trivia.ARG_UNIDAD_ID) { type = NavType.IntType },
                navArgument(Screen.Trivia.ARG_MODO) {
                    type = NavType.StringType
                    defaultValue = ModoPractica.Unidad.clave
                },
                navArgument(Screen.Trivia.ARG_DIFICULTAD) {
                    type = NavType.StringType
                    defaultValue = Screen.Trivia.TODAS
                }
            )
        ) { entry ->
            val args = entry.arguments
            val dificultad = args?.getString(Screen.Trivia.ARG_DIFICULTAD)
                ?.takeUnless { it == Screen.Trivia.TODAS }
            TriviaScreen(
                modo = ModoPractica.desde(args?.getString(Screen.Trivia.ARG_MODO)),
                unidadId = args?.getInt(Screen.Trivia.ARG_UNIDAD_ID) ?: 0,
                dificultad = dificultad,
                onBack = { nav.popBackStack() }
            )
        }

        composable(
            route = Screen.Caso.route,
            arguments = listOf(
                navArgument(Screen.Caso.ARG_CASO_ID) { type = NavType.IntType }
            )
        ) { entry ->
            val casoId = entry.arguments?.getInt(Screen.Caso.ARG_CASO_ID) ?: 1
            CasoScreen(
                casoId = casoId,
                onBack = { nav.popBackStack() }
            )
        }
    }
}
