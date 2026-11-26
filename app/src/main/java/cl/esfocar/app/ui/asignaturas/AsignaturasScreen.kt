
package cl.esfocar.app.ui.asignaturas

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.esfocar.app.ui.AppViewModelProvider
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.LinearProgressIndicator
import cl.esfocar.app.data.repository.formatearNota

@Composable
fun AsignaturasScreen(
    onUnidadClick: (Int) -> Unit = {}
) {

    val viewModel: AsignaturasViewModel =
        viewModel(factory = AppViewModelProvider.Factory)

    val asignaturas by viewModel.asignaturas.collectAsStateWithLifecycle()
    val progreso by viewModel.progreso.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Text(
            text = "Mis asignaturas",
            style = MaterialTheme.typography.headlineMedium
        )

        Text(
            text = "Selecciona una asignatura para ver sus unidades.",
            style = MaterialTheme.typography.bodyMedium
        )

        if (asignaturas.isEmpty()) {
            Text("No hay asignaturas disponibles.")
        }

        asignaturas.forEach { item ->

            val progresoAsignatura = progreso.find {
                it.asignatura.id == item.asignatura.id
            }

            val porcentaje = ((progresoAsignatura?.progreso ?: 0f) * 100).toInt()

            val nota = progresoAsignatura?.nota

            var abierta by remember(item.asignatura.id) {
                mutableStateOf(false)
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column {

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { abierta = !abierta }
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.asignatura.nombre,
                                style = MaterialTheme.typography.titleMedium
                            )

                            Text(
                                text = item.asignatura.descripcion,
                                style = MaterialTheme.typography.bodySmall
                            )
                            Spacer(modifier = Modifier.height(8.dp))

                            Text(
                                text = "Progreso: $porcentaje%",
                                style = MaterialTheme.typography.bodyMedium
                            )

                            LinearProgressIndicator(
                                progress = { porcentaje / 100f },
                                modifier = Modifier.fillMaxWidth()
                            )

                            Text(
                                text = if (nota != null) {
                                    "Nota: ${formatearNota(nota)}"
                                } else {
                                    "Nota: Sin evaluar"
                                },
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }

                        Icon(
                            imageVector = Icons.Default.ExpandMore,
                            contentDescription = "Mostrar unidades"
                        )
                    }

                    AnimatedVisibility(visible = abierta) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            item.unidades.forEachIndexed { index, unidad ->
                                Text(
                                    text = "Unidad ${index + 1}: ${unidad.nombre}",
                                    style = MaterialTheme.typography.bodyLarge,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            onUnidadClick(unidad.id)
                                        }
                                        .padding(vertical = 12.dp)
                                )
                            }
                        }
                    }
                }
            }
        }


        Spacer(modifier = Modifier.height(16.dp))
    }
}
