package cl.esfocar.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = EsfocarGreen,
    onPrimary = Color.White,
    primaryContainer = EsfocarGreenContainer,
    onPrimaryContainer = Color(0xFF00210F),
    secondary = EsfocarYellow,
    onSecondary = Color(0xFF241A00),
    secondaryContainer = EsfocarYellowContainer,
    onSecondaryContainer = Color(0xFF241A00),
    background = SurfaceLight,
    surface = SurfaceLight
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFF8DD9A8),
    onPrimary = Color(0xFF00391C),
    primaryContainer = Color(0xFF0E4E2C),
    onPrimaryContainer = EsfocarGreenContainer,
    secondary = EsfocarYellow,
    onSecondary = Color(0xFF241A00),
    secondaryContainer = Color(0xFF584400),
    onSecondaryContainer = EsfocarYellowContainer,
    background = SurfaceDark,
    surface = SurfaceDark
)

@Composable
fun EsfocarTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        content = content
    )
}
