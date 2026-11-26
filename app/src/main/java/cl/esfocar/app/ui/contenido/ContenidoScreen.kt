
package cl.esfocar.app.ui.contenido

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.esfocar.app.EsfocarApplication

@Composable
fun ContenidoScreen(
    unidadId: Int,
    onPracticar: () -> Unit = {},
    onCasoClick: (Int) -> Unit = {}
) {
    val context = LocalContext.current
    val app = context.applicationContext as EsfocarApplication

    val factory = remember(unidadId) {
        object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return ContenidoViewModel(
                    unidadId,
                    app.container.catalogoRepository
                ) as T
            }
        }
    }

    val viewModel: ContenidoViewModel = viewModel(
        key = "contenido_$unidadId",
        factory = factory
    )

    val estado by viewModel.estado.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (estado == null) {
            CircularProgressIndicator()
        } else {
            val datos = estado!!

            if (datos.unidad == null) {
                Text("No se encontró la unidad solicitada.")
            } else {
                Text(
                    text = datos.unidad.nombre,
                    style = MaterialTheme.typography.headlineSmall
                )

                Text(
                    text = datos.unidad.asignatura,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "Contenidos",
                    style = MaterialTheme.typography.titleLarge
                )

                if (datos.contenidos.isEmpty()) {
                    Text("Esta unidad todavía no tiene contenidos.")
                }

                datos.contenidos.forEach { contenido ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = contenido.titulo,
                                style = MaterialTheme.typography.titleMedium
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(text = contenido.texto)

                            if (contenido.fuente.isNotBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Fuente: ${contenido.fuente}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                        }
                    }
                }

                if (datos.totalPreguntas > 0) {
                    Button(
                        onClick = onPracticar,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Practicar trivia (${datos.totalPreguntas} preguntas)")
                    }
                }

                if (datos.casos.isNotEmpty()) {
                    Text(
                        text = "Casos disponibles",
                        style = MaterialTheme.typography.titleLarge
                    )

                    datos.casos.forEach { caso ->
                        Card(
                            onClick = { onCasoClick(caso.id) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = caso.titulo,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(text = caso.situacion)
                            }
                        }
                    }
                }
            }
        }
    }
}
