package com.duoc.esfocar.app.ui

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.duoc.esfocar.app.ui.components.EsfocarTopAppBar
import com.duoc.esfocar.app.ui.components.EstadoVacio
import com.duoc.esfocar.app.ui.components.TarjetaContenido
import com.duoc.esfocar.app.ui.theme.EsfocarTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

/** Pruebas de UI de los componentes compartidos (se ejecutan en emulador o teléfono). */
@RunWith(AndroidJUnit4::class)
class ComponentesUiTest {

    @get:Rule
    val compose = createComposeRule()

    @Test
    fun estadoVacio_muestra_mensaje_y_ejecuta_la_accion() {
        var acciones = 0
        var volver = 0
        compose.setContent {
            EsfocarTheme {
                EstadoVacio(
                    mensaje = "Aún no guardas nada.",
                    accion = "Explorar contenidos",
                    onAccion = { acciones++ },
                    onVolver = { volver++ }
                )
            }
        }

        compose.onNodeWithText("Aún no guardas nada.").assertIsDisplayed()
        compose.onNodeWithText("Explorar contenidos").assertIsEnabled().performClick()
        compose.onNodeWithText("Volver").performClick()

        assertEquals(1, acciones)
        assertEquals(1, volver)
    }

    @Test
    fun barraSuperior_muestra_titulo_y_el_boton_volver_funciona() {
        var volvio = false
        compose.setContent {
            EsfocarTheme { EsfocarTopAppBar(title = "Esfocarito", subtitle = "Asistente", onBack = { volvio = true }) }
        }

        compose.onNodeWithText("Esfocarito").assertIsDisplayed()
        compose.onNodeWithContentDescription("Volver").performClick()
        assertEquals(true, volvio)
    }

    @Test
    fun tarjetaContenido_muestra_titulo_y_texto() {
        compose.setContent {
            EsfocarTheme {
                TarjetaContenido(
                    titulo = "Función del carabinero",
                    texto = "Texto de ejemplo",
                    favorito = false,
                    nota = "",
                    onFavorito = {},
                    onGuardarNota = {}
                )
            }
        }

        compose.onNodeWithText("Función del carabinero").assertIsDisplayed()
        compose.onNodeWithText("Texto de ejemplo").assertIsDisplayed()
    }
}
