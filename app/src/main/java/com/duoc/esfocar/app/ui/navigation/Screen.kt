package com.duoc.esfocar.app.ui.navigation

import android.net.Uri
import com.duoc.esfocar.app.data.repository.ModoPractica

/**
 * Rutas de navegación de la app.
 *
 * Navegación funcional entre las 6 pantallas.
 */
sealed class Screen(val route: String) {

    data object Home : Screen("home")

    data object Asignaturas : Screen("asignaturas")

    data object Progreso : Screen("progreso")

    data object Contenido : Screen("contenido/{unidadId}") {
        const val ARG_UNIDAD_ID = "unidadId"
        fun create(unidadId: Int) = "contenido/$unidadId"
    }

    data object Practicar : Screen("practicar")

    data object Asistente : Screen("asistente")

    data object Ajustes : Screen("ajustes")

    data object Buscar : Screen("buscar")

    data object Favoritos : Screen("favoritos")

    /** Simulacro cronometrado; [ARG_ASIGNATURA] 0 = todas las asignaturas. */
    data object Simulacro : Screen("simulacro?asignatura={asignatura}") {
        const val ARG_ASIGNATURA = "asignatura"
        fun create(asignaturaId: Int = 0) = "simulacro?asignatura=$asignaturaId"
    }

    /** Trivia de una unidad, práctica aleatoria o repaso de falladas (con filtro de dificultad). */
    data object Trivia : Screen("trivia/{unidadId}?modo={modo}&dificultad={dificultad}") {
        const val ARG_UNIDAD_ID = "unidadId"
        const val ARG_MODO = "modo"
        const val ARG_DIFICULTAD = "dificultad"
        const val TODAS = "todas"

        fun create(
            unidadId: Int = 0,
            modo: ModoPractica = ModoPractica.Unidad,
            dificultad: String? = null
        ) = "trivia/$unidadId?modo=${modo.clave}&dificultad=${Uri.encode(dificultad ?: TODAS)}"
    }

    data object Caso : Screen("caso/{casoId}") {
        const val ARG_CASO_ID = "casoId"
        fun create(casoId: Int) = "caso/$casoId"
    }
}
