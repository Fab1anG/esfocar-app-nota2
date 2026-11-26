package com.duoc.esfocar.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

private val EsfocarLightColors = lightColorScheme(
    primary = VerdeCarabineros,
    onPrimary = Color.White,
    primaryContainer = VerdeClaro,
    onPrimaryContainer = VerdeCarabinerosOscuro,
    secondary = DoradoEscudo,
    onSecondary = Color(0xFF1C1200),
    secondaryContainer = DoradoClaro,
    onSecondaryContainer = DoradoOscuro,
    tertiary = VerdeMedio,
    onTertiary = Color.White,
    background = FondoClaro,
    onBackground = VerdeCarabinerosOscuro,
    surface = SuperficieClara,
    onSurface = VerdeCarabinerosOscuro,
    surfaceVariant = VerdeClaro,
    onSurfaceVariant = VerdeCarabinerosOscuro,
    outline = VerdeMedio,
    error = ErrorRespuesta,
    surfaceTint = Color.Transparent,
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFAFBF8),
    surfaceContainer = Color(0xFFEFF3EC),
    surfaceContainerHigh = Color(0xFFE6ECE2),
    surfaceContainerHighest = Color(0xFFDDE5D9)
)

private val EsfocarDarkColors = darkColorScheme(
    primary = VerdeClaro,
    onPrimary = VerdeCarabinerosOscuro,
    primaryContainer = VerdeCarabineros,
    onPrimaryContainer = Color.White,
    secondary = DoradoClaro,
    onSecondary = DoradoOscuro,
    secondaryContainer = DoradoOscuro,
    onSecondaryContainer = DoradoClaro,
    tertiary = VerdeMedio,
    onTertiary = Color.White,
    background = FondoOscuro,
    onBackground = TextoClaro,
    surface = SuperficieOscura,
    onSurface = TextoClaro,
    surfaceVariant = VerdeCarabineros,
    onSurfaceVariant = VerdeClaro,
    outline = VerdeMedio,
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    surfaceTint = Color.Transparent,
    surfaceContainerLowest = Color(0xFF1C2820),
    surfaceContainerLow = Color(0xFF17201A),
    surfaceContainer = Color(0xFF1E2922),
    surfaceContainerHigh = Color(0xFF26332B),
    surfaceContainerHighest = Color(0xFF2E3D34)
)

@Composable
fun EsfocarTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // Se desactiva el color dinámico a propósito: la identidad institucional
    // (verde y dorado) debe mantenerse igual en todos los dispositivos.
    val colorScheme = if (darkTheme) EsfocarDarkColors else EsfocarLightColors

    MaterialTheme(
        colorScheme = colorScheme,
        typography = EsfocarTypography,
        content = content
    )
}

/** Verdadero cuando el tema activo es oscuro (respeta el ajuste de la app, no solo el del sistema). */
val ColorScheme.esOscuro: Boolean get() = background.luminance() < 0.5f

/** Verde de acierto legible sobre superficies oscuras (el verde base solo llega a 2,9:1 sobre ellas). */
val AciertoClaro = Color(0xFF6FD79A)

/** Rojo de error legible sobre superficies oscuras (el rojo base solo llega a 2,3:1 sobre ellas). */
val ErrorClaro = Color(0xFFFFB4AB)

/** Color para texto e íconos de acierto: contraste AA (4,5:1) en modo claro y oscuro. */
@Composable
@ReadOnlyComposable
fun aciertoColor(): Color = if (MaterialTheme.colorScheme.esOscuro) AciertoClaro else Acierto

/** Color para texto e íconos de error: contraste AA (4,5:1) en modo claro y oscuro. */
@Composable
@ReadOnlyComposable
fun errorColor(): Color = if (MaterialTheme.colorScheme.esOscuro) ErrorClaro else ErrorRespuesta
