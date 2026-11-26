package com.duoc.esfocar.app.ui.screens.caso

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.duoc.esfocar.app.ui.appViewModel
import com.duoc.esfocar.app.ui.components.EstadoCargando
import com.duoc.esfocar.app.ui.components.EstadoVacio
import com.duoc.esfocar.app.ui.components.EsfocarTopAppBar
import com.duoc.esfocar.app.ui.components.Insignia
import com.duoc.esfocar.app.ui.components.MascotMood
import com.duoc.esfocar.app.ui.components.MascotaCompacta
import com.duoc.esfocar.app.ui.components.TarjetaEsfocar
import com.duoc.esfocar.app.ui.components.TituloSeccion
import com.duoc.esfocar.app.ui.screens.trivia.Alternativa

/** Quita el prefijo "Situación: " y deja la primera letra en mayúscula. */
private fun tituloLimpio(titulo: String) =
    titulo.removePrefix("Situación: ").replaceFirstChar { it.uppercase() }

@Composable
fun CasoScreen(
    casoId: Int,
    onBack: () -> Unit
) {
    val viewModel = appViewModel(key = "caso$casoId") {
        CasoViewModel(casoId, it.catalogoRepository, it.resultadoRepository)
    }
    val estado by viewModel.estado.collectAsState()
    val caso = estado.caso
    val seleccionada = estado.seleccionada
    val respondida = seleccionada != null

    Scaffold(
        topBar = {
            EsfocarTopAppBar(
                title = "Análisis de caso",
                subtitle = caso?.caso?.titulo?.let(::tituloLimpio),
                onBack = onBack
            )
        },
        bottomBar = {
            // Mismo patrón que la trivia: la acción queda a la mano al responder.
            AnimatedVisibility(
                visible = respondida && caso != null,
                enter = slideInVertically { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut()
            ) {
                Surface(shadowElevation = 8.dp, color = MaterialTheme.colorScheme.surfaceContainerLow) {
                    Button(
                        onClick = onBack,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) { Text("Volver a la unidad") }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            if (estado.cargando) {
                EstadoCargando()
                return@Column
            }
            if (caso == null) {
                EstadoVacio("No se encontró el caso solicitado.", onVolver = onBack)
                return@Column
            }

            TarjetaEsfocar(modifier = Modifier.fillMaxWidth()) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Insignia(icono = Icons.Filled.Gavel, tamano = 40.dp)
                        Column(modifier = Modifier.padding(start = 12.dp)) {
                            Text(
                                text = "SITUACIÓN",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = tituloLimpio(caso.caso.titulo),
                                style = MaterialTheme.typography.titleMedium
                            )
                        }
                    }
                    Text(text = caso.caso.situacion, style = MaterialTheme.typography.bodyLarge)
                }
            }

            TituloSeccion("¿Cuál es la actuación más adecuada?")

            caso.alternativas.forEachIndexed { i, alternativa ->
                Alternativa(
                    texto = alternativa.texto,
                    retroalimentacion = alternativa.retroalimentacion,
                    letra = ('A' + i).toString(),
                    respondida = respondida,
                    esCorrecta = alternativa.esRecomendada,
                    esSeleccionada = seleccionada == i,
                    onClick = { viewModel.responder(i) }
                )
            }

            MascotaCompacta(
                mood = when {
                    !respondida -> MascotMood.Pensando
                    caso.alternativas[seleccionada!!].esRecomendada -> MascotMood.Acierto
                    else -> MascotMood.Error
                },
                mensaje = if (!respondida) "Analiza la situación y elige la mejor actuación." else
                    if (caso.alternativas[seleccionada!!].esRecomendada) MascotMood.Acierto.mensaje else MascotMood.Error.mensaje
            )
        }
    }
}
