package com.duoc.esfocar.app.ui.screens.bienvenida

import com.duoc.esfocar.app.ui.Validacion
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.duoc.esfocar.app.ui.components.EsfocarSprite
import com.duoc.esfocar.app.ui.components.MascotMood
import com.duoc.esfocar.app.ui.theme.DoradoClaro
import com.duoc.esfocar.app.ui.theme.DoradoEscudo
import com.duoc.esfocar.app.ui.theme.VerdeCarabineros
import com.duoc.esfocar.app.ui.theme.VerdeCarabinerosOscuro
import kotlinx.coroutines.launch

private const val PAGINAS = 3

@OptIn(ExperimentalFoundationApi::class)
/** Tres pantallas que presentan la app y a Esfocarito; la última pide el nombre para el saludo. */
@Composable
fun BienvenidaScreen(onTerminar: (nombre: String) -> Unit) {
    val pager = rememberPagerState(pageCount = { PAGINAS })
    val scope = rememberCoroutineScope()
    var nombre by remember { mutableStateOf("") }
    val errorNombre = Validacion.nombre(nombre)
    val ultima = pager.currentPage == PAGINAS - 1

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(VerdeCarabineros, VerdeCarabinerosOscuro)))
            .statusBarsPadding()
            .navigationBarsPadding()
            .imePadding()
    ) {
        Column(modifier = Modifier.fillMaxSize().padding(24.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                if (!ultima) {
                    TextButton(onClick = { onTerminar(nombre) }) { Text("Saltar", color = DoradoClaro) }
                } else {
                    Box(Modifier.height(48.dp))
                }
            }

            HorizontalPager(state = pager, modifier = Modifier.weight(1f)) { pagina ->
                Column(
                    modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    when (pagina) {
                        0 -> Pagina(
                            mood = MascotMood.Saludo,
                            titulo = "Bienvenido a ESFOCAR",
                            texto = "Soy Esfocarito, tu asistente de estudio. Aquí repasas el contenido " +
                                "de tus asignaturas y te autoevalúas con preguntas y casos prácticos."
                        )
                        1 -> Pagina(
                            mood = MascotMood.Acierto,
                            titulo = "Estudia a tu ritmo",
                            texto = "Todo funciona sin conexión. Responde cada día para sumar racha, " +
                                "cumplir tu meta y desbloquear logros. Practica con un simulacro de 30 preguntas."
                        )
                        else -> {
                            Pagina(
                                mood = MascotMood.Neutral,
                                titulo = "¿Cómo te llamo?",
                                texto = "Tu nombre se queda en este teléfono; solo lo uso para saludarte."
                            )
                            OutlinedTextField(
                                value = nombre,
                                onValueChange = { nombre = it.take(Validacion.NOMBRE_MAX + 1) },
                                label = { Text("Tu nombre (opcional)") },
                                singleLine = true,
                                isError = errorNombre != null,
                                supportingText = {
                                    Text(errorNombre ?: "${nombre.trim().length}/${Validacion.NOMBRE_MAX}")
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    errorTextColor = Color.White,
                                    errorBorderColor = Color(0xFFFFB4AB),
                                    errorLabelColor = Color(0xFFFFB4AB),
                                    errorSupportingTextColor = Color(0xFFFFB4AB),
                                    focusedSupportingTextColor = Color.White.copy(alpha = 0.8f),
                                    unfocusedSupportingTextColor = Color.White.copy(alpha = 0.8f),
                                    focusedTextColor = Color.White,
                                    unfocusedTextColor = Color.White,
                                    focusedBorderColor = DoradoClaro,
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.5f),
                                    focusedLabelColor = DoradoClaro,
                                    unfocusedLabelColor = Color.White.copy(alpha = 0.8f),
                                    cursorColor = DoradoClaro
                                ),
                                modifier = Modifier.fillMaxWidth().padding(top = 16.dp)
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                repeat(PAGINAS) { i ->
                    Box(
                        modifier = Modifier
                            .semantics { contentDescription = "Página ${i + 1} de $PAGINAS" + if (i == pager.currentPage) ", actual" else "" }
                            .padding(4.dp)
                            .size(if (i == pager.currentPage) 12.dp else 8.dp)
                            .clip(CircleShape)
                            .background(if (i == pager.currentPage) DoradoEscudo else Color.White.copy(alpha = 0.4f))
                    )
                }
            }

            Button(
                enabled = !ultima || errorNombre == null,
                onClick = {
                    if (ultima) onTerminar(nombre)
                    else scope.launch { pager.animateScrollToPage(pager.currentPage + 1) }
                },
                colors = ButtonDefaults.buttonColors(containerColor = DoradoEscudo, contentColor = Color(0xFF1C1200)),
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) { Text(if (ultima) "Comenzar" else "Siguiente") }
        }
    }
}

@Composable
private fun Pagina(mood: MascotMood, titulo: String, texto: String) {
    // En pantallas bajas (o horizontal) la mascota se achica para dejar lugar al texto.
    val alto = if (LocalConfiguration.current.screenHeightDp < 640) 120.dp else 200.dp
    EsfocarSprite(mood = mood, alto = alto)
    Text(
        text = titulo,
        style = MaterialTheme.typography.headlineMedium,
        color = Color.White,
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(top = 16.dp)
    )
    Text(
        text = texto,
        style = MaterialTheme.typography.bodyLarge,
        color = Color.White.copy(alpha = 0.9f),
        textAlign = TextAlign.Center,
        modifier = Modifier.padding(top = 12.dp)
    )
}
