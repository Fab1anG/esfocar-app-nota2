package com.duoc.esfocar.app.ui.navigation

import androidx.compose.runtime.getValue
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Quiz
import androidx.compose.material.icons.outlined.School
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

/** Pestañas de la barra inferior y su navegación entre ellas. */
internal enum class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val iconActivo: ImageVector
) {
    Inicio(Screen.Home.route, "Inicio", Icons.Outlined.Home, Icons.Filled.Home),
    Asignaturas(Screen.Asignaturas.route, "Asignaturas", Icons.Outlined.School, Icons.Filled.School),
    Practicar(Screen.Practicar.route, "Practicar", Icons.Outlined.Quiz, Icons.Filled.Quiz),
    Progreso(Screen.Progreso.route, "Progreso", Icons.Outlined.BarChart, Icons.Filled.BarChart)
}

internal val RUTAS_TAB = BottomNavItem.entries.map { it.route }.toSet()
internal fun String?.esTab() = this in RUTAS_TAB

internal fun NavController.navigateToTab(route: String) {
    navigate(route) {
        popUpTo(Screen.Home.route) { saveState = true } // al cambiar de pestaña, guarda el estado de la anterior
        launchSingleTop = true                          // no apila la misma pestaña dos veces
        restoreState = true                             // al volver, restaura el estado guardado (scroll, etc.)
    }
}

@Composable
internal fun EsfocarBottomBar(
    currentRoute: String?,
    navController: NavController
) {
    val haptico = LocalHapticFeedback.current
    Column {
        // Filete dorado sobre la barra, igual que bajo la barra superior.
        Box(
            Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(MaterialTheme.colorScheme.secondary)
        )
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
            tonalElevation = 0.dp
        ) {
            BottomNavItem.entries.forEach { item ->
                val seleccionado = currentRoute == item.route
                // El ícono "late" un poco al activarse la pestaña.
                val escala by animateFloatAsState(
                    targetValue = if (seleccionado) 1.12f else 1f,
                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
                    label = "escala-${item.route}"
                )
                NavigationBarItem(
                    selected = seleccionado,
                    onClick = {
                        if (!seleccionado) {
                            haptico.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            navController.navigateToTab(item.route)
                        }
                    },
                    icon = {
                        Icon(
                            imageVector = if (seleccionado) item.iconActivo else item.icon,
                            contentDescription = null,
                            modifier = Modifier.scale(escala)
                        )
                    },
                    label = {
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = if (seleccionado) FontWeight.Bold else FontWeight.Medium
                        )
                    },
                    alwaysShowLabel = true,
                    colors = NavigationBarItemDefaults.colors(
                        // Tono propio: en oscuro el indicador es verde claro y el ícono verde oscuro.
                        selectedIconColor = MaterialTheme.colorScheme.onPrimary,
                        selectedTextColor = MaterialTheme.colorScheme.onSurface,
                        indicatorColor = MaterialTheme.colorScheme.primary,
                        unselectedIconColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f),
                        unselectedTextColor = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.78f)
                    )
                )
            }
        }
    }
}
