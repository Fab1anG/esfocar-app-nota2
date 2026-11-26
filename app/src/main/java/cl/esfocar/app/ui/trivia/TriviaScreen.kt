package cl.esfocar.app.ui.trivia

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.esfocar.app.EsfocarApplication
import cl.esfocar.app.data.repository.formatearNota

@Composable
fun TriviaScreen(unidadId: Int) {
    val app = LocalContext.current.applicationContext as EsfocarApplication

    val factory = remember(unidadId) {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return TriviaViewModel(
                    unidadId,
                    app.container.catalogoRepository,
                    app.container.resultadoRepository
                ) as T
            }
        }
    }

    val vm: TriviaViewModel = viewModel(
        key = "trivia_$unidadId",
        factory = factory
    )

    val estado by vm.estado.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        when {
            estado.cargando -> {
                CircularProgressIndicator()
            }

            estado.preguntas.isEmpty() -> {
                Text("Esta unidad no tiene preguntas disponibles.")
            }

            estado.terminado -> {
                Text(
                    "¡Trivia terminada!",
                    style = MaterialTheme.typography.headlineMedium
                )

                Text("Respuestas correctas: ${estado.aciertos} de ${estado.preguntas.size}")

                Text(
                    "Nota: ${formatearNota(estado.nota)}",
                    style = MaterialTheme.typography.titleLarge
                )

                Button(onClick = vm::reintentar) {
                    Text("Volver a intentar")
                }
            }

            else -> {
                val pregunta = estado.preguntaActual!!

                Text(
                    "Pregunta ${estado.indice + 1} de ${estado.preguntas.size}",
                    style = MaterialTheme.typography.titleMedium
                )

                LinearProgressIndicator(
                    progress = {
                        (estado.indice + 1).toFloat() / estado.preguntas.size
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Text(
                    pregunta.pregunta.enunciado,
                    style = MaterialTheme.typography.titleLarge
                )

                pregunta.alternativas.forEachIndexed { indice, alternativa ->
                    val respondida = estado.seleccionada != null

                    OutlinedButton(
                        onClick = { vm.responder(indice) },
                        enabled = !respondida,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(alternativa.texto)
                    }

                    if (respondida && estado.seleccionada == indice) {
                        Text(
                            if (alternativa.esCorrecta)
                                "¡Correcto! ✅"
                            else
                                "Respuesta incorrecta ❌"
                        )

                        if (alternativa.retroalimentacion.isNotBlank()) {
                            Text(alternativa.retroalimentacion)
                        }
                    }
                }

                if (estado.seleccionada != null) {
                    Button(
                        onClick = vm::siguiente,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            if (estado.indice == estado.preguntas.lastIndex)
                                "Ver resultado"
                            else
                                "Siguiente pregunta"
                        )
                    }
                }
            }
        }
    }
}
