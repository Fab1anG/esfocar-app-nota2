
package cl.esfocar.app.ui.caso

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

@Composable
fun CasoScreen(casoId: Int) {
    val app = LocalContext.current.applicationContext as EsfocarApplication

    val factory = remember(casoId) {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return CasoViewModel(
                    casoId,
                    app.container.catalogoRepository,
                    app.container.resultadoRepository
                ) as T
            }
        }
    }

    val vm: CasoViewModel = viewModel(
        key = "caso_$casoId",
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

            estado.caso == null -> {
                Text("No se encontró el caso solicitado.")
            }

            else -> {
                val caso = estado.caso!!
                val seleccionada = estado.seleccionada

                Text(
                    text = caso.caso.titulo,
                    style = MaterialTheme.typography.headlineSmall
                )

                Card(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = caso.caso.situacion,
                        modifier = Modifier.padding(16.dp)
                    )
                }

                Text(
                    text = "¿Cuál es la actuación más adecuada?",
                    style = MaterialTheme.typography.titleMedium
                )

                caso.alternativas.forEachIndexed { indice, alternativa ->
                    OutlinedButton(
                        onClick = { vm.responder(indice) },
                        enabled = seleccionada == null,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(alternativa.texto)
                    }

                    if (seleccionada == indice) {
                        Text(
                            if (alternativa.esRecomendada)
                                "¡Actuación recomendada! "
                            else
                                "Esta no es la actuación recomendada."
                        )

                        if (alternativa.retroalimentacion.isNotBlank()) {
                            Text(alternativa.retroalimentacion)
                        }
                    }
                }

                if (seleccionada != null) {
                    Text(
                        "Caso respondido",
                        style = MaterialTheme.typography.titleMedium
                    )
                }
            }
        }
    }
}
