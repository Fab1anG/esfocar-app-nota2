package com.duoc.esfocar.app

import android.graphics.Color
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density
import com.duoc.esfocar.app.data.repository.TemaApp
import com.duoc.esfocar.app.ui.navigation.EsfocarApp
import com.duoc.esfocar.app.ui.theme.EsfocarTheme
import com.duoc.esfocar.app.widget.ProgresoWidget

class MainActivity : ComponentActivity() {
    override fun onStop() {
        super.onStop()
        // El widget de inicio muestra la racha y el repaso: se refresca al salir de la app.
        ProgresoWidget.actualizar(applicationContext)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val preferencias = (application as EsfocarApplication).preferencias
        setContent {
            val tema by preferencias.tema.collectAsState()
            val tamano by preferencias.tamano.collectAsState()
            val oscuro = when (tema) {
                TemaApp.Sistema -> isSystemInDarkTheme()
                TemaApp.Claro -> false
                TemaApp.Oscuro -> true
            }

            // La barra superior es siempre verde institucional (iconos claros); los iconos de la
            // barra de navegación del sistema dependen del tema elegido.
            DisposableEffect(oscuro) {
                enableEdgeToEdge(
                    statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
                    navigationBarStyle = if (oscuro) SystemBarStyle.dark(Color.TRANSPARENT)
                    else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                )
                onDispose { }
            }

            // El tamaño elegido multiplica el tamaño de letra que ya tiene el sistema.
            val densidad = LocalDensity.current
            CompositionLocalProvider(
                LocalDensity provides Density(densidad.density, densidad.fontScale * tamano.escala)
            ) {
                EsfocarTheme(darkTheme = oscuro) {
                    EsfocarApp()
                }
            }
        }
    }
}
