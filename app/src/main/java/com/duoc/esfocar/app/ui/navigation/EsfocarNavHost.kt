package com.duoc.esfocar.app.ui.navigation

import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBars
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.duoc.esfocar.app.EsfocarApplication
import com.duoc.esfocar.app.ui.components.DialogoNuevoNivel
import com.duoc.esfocar.app.ui.components.DraggableMascot
import com.duoc.esfocar.app.ui.components.LocalAbrirAsistente
import com.duoc.esfocar.app.ui.components.LocalNivel
import com.duoc.esfocar.app.ui.screens.bienvenida.BienvenidaScreen

/** Espera a que la base local tenga su contenido inicial y luego muestra la navegación. */
@Composable
fun EsfocarApp() {
    val app = LocalContext.current.applicationContext as EsfocarApplication
    val datosListos by app.datosListos.collectAsState()

    val bienvenidaVista by app.preferencias.bienvenidaVista.collectAsState()

    if (datosListos && !bienvenidaVista) {
        BienvenidaScreen(onTerminar = { nombre ->
            app.preferencias.guardarNombre(nombre)
            app.preferencias.marcarBienvenidaVista()
        })
    } else if (datosListos) {
        EsfocarNavigation()
    } else {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
    }
}

@Composable
private fun EsfocarNavigation() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route

    val tabRoutes = RUTAS_TAB
    val showBottomBar = currentRoute in tabRoutes

    // Burbuja minimizada de Esfocarito en la navegación general. En Trivia y Casos la mascota va
    // completa dentro de la pantalla, y en el chat ya es la protagonista.
    val showBubble = (currentRoute in tabRoutes && currentRoute != Screen.Home.route) || currentRoute == Screen.Contenido.route

    val abrirAsistente = remember(navController) {
        { navController.navigate(Screen.Asistente.route) { launchSingleTop = true } }
    }

    // Grado de Esfocarito (según la mejor racha) y celebración única al subir de grado.
    val app = androidx.compose.ui.platform.LocalContext.current.applicationContext as com.duoc.esfocar.app.EsfocarApplication
    val estudio by remember { app.resultadoRepository.observarEstudio() }.collectAsState(initial = null)
    val nivel = estudio?.nivel ?: com.duoc.esfocar.app.data.repository.Nivel.Carabinero
    val celebrado by app.preferencias.nivelCelebrado.collectAsState()
    val subio = estudio != null && nivel.ordinal > celebrado

    // La burbuja se atenúa mientras el contenido se desplaza y vuelve sola al quedar quieto.
    var ultimoScroll by remember { mutableStateOf(0L) }
    var desplazando by remember { mutableStateOf(false) }
    val conexionScroll = remember {
        object : NestedScrollConnection {
            override fun onPreScroll(available: Offset, source: NestedScrollSource): Offset {
                if (available.y != 0f) {
                    desplazando = true
                    ultimoScroll = System.nanoTime()
                }
                return Offset.Zero
            }
        }
    }
    LaunchedEffect(ultimoScroll) {
        if (ultimoScroll != 0L) {
            kotlinx.coroutines.delay(900)
            desplazando = false
        }
    }

    CompositionLocalProvider(LocalAbrirAsistente provides abrirAsistente, LocalNivel provides nivel) {
        if (subio) {
            DialogoNuevoNivel(nivel = nivel, onCerrar = { app.preferencias.marcarNivelCelebrado(nivel) })
        }
        // Sin inset superior: cada pantalla dibuja su barra verde bajo la barra de estado.
        Scaffold(
            contentWindowInsets = WindowInsets.systemBars.only(WindowInsetsSides.Bottom),
            bottomBar = {
                if (showBottomBar) {
                    EsfocarBottomBar(currentRoute = currentRoute, navController = navController)
                }
            }
        ) { innerPadding ->
            // En tabletas y en horizontal el contenido no se estira: queda centrado, con ancho máximo.
            Box(
                modifier = Modifier.padding(innerPadding).consumeWindowInsets(innerPadding).fillMaxSize(),
                contentAlignment = Alignment.TopCenter
            ) {
                Box(modifier = Modifier.widthIn(max = 840.dp).fillMaxSize().nestedScroll(conexionScroll)) {
                    EsfocarNavHost(navController)
                }

                AnimatedVisibility(
                    visible = showBubble,
                    enter = fadeIn() + scaleIn(),
                    exit = fadeOut() + scaleOut(),
                    modifier = Modifier.fillMaxSize()
                ) {
                    DraggableMascot(onClick = abrirAsistente, atenuada = desplazando)
                }
            }
        }
    }
}
