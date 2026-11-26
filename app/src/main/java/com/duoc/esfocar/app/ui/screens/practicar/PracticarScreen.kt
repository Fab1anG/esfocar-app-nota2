package com.duoc.esfocar.app.ui.screens.practicar

import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.ui.draw.alpha
import com.duoc.esfocar.app.ui.components.Insignia
import com.duoc.esfocar.app.ui.components.TarjetaEsfocar
import com.duoc.esfocar.app.ui.components.TituloSeccion
import com.duoc.esfocar.app.ui.components.aparece
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.TextButton
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.duoc.esfocar.app.data.repository.ModoPractica
import com.duoc.esfocar.app.data.repository.PREGUNTAS_POR_SESION
import com.duoc.esfocar.app.ui.appViewModel
import com.duoc.esfocar.app.ui.components.EsfocarTopAppBar

@Composable
fun PracticarScreen(onIniciar: (ModoPractica, String?) -> Unit, onSimulacro: (Int) -> Unit) {
    val viewModel = appViewModel { PracticarViewModel(it.practicaRepository, it.catalogoRepository) }
    val asignaturas by viewModel.asignaturas.collectAsState()
    var eligiendoSimulacro by remember { mutableStateOf(false) }
    val dificultades by viewModel.dificultades.collectAsState()
    val dificultad by viewModel.dificultad.collectAsState()
    val falladas by viewModel.falladas.collectAsState()
    val paraRepasar by viewModel.paraRepasar.collectAsState()

    Scaffold(
        topBar = { EsfocarTopAppBar(title = "Practicar", subtitle = "Autoevaluación con retroalimentación inmediata") }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TituloSeccion("Dificultad")
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = dificultad == null,
                        onClick = { viewModel.elegirDificultad(null) },
                        label = { Text("Todas") }
                    )
                }
                items(dificultades) { d ->
                    FilterChip(
                        selected = dificultad == d,
                        onClick = { viewModel.elegirDificultad(d) },
                        label = { Text(d) }
                    )
                }
            }

            ModoCard(
                modifier = Modifier.aparece(1),
                titulo = "Simulacro con cronómetro",
                detalle = "Como el examen real: $PREGUNTAS_POR_SESION preguntas en 45 minutos, sin ayuda, y nota final por asignatura.",
                icono = Icons.Filled.Timer,
                onClick = { eligiendoSimulacro = true }
            )
            ModoCard(
                modifier = Modifier.aparece(2),
                titulo = "Repaso del día",
                detalle = if (paraRepasar == 0) "Nada pendiente hoy. Las falladas vuelven a los 1, 3 y 7 días."
                else "$paraRepasar pregunta(s) que ya toca repasar (repetición espaciada).",
                icono = Icons.Filled.EventRepeat,
                habilitado = paraRepasar > 0,
                onClick = { onIniciar(ModoPractica.Espaciado, dificultad) }
            )
            ModoCard(
                modifier = Modifier.aparece(3),
                titulo = "Práctica aleatoria",
                detalle = "Preguntas de todas las asignaturas, en desorden (hasta $PREGUNTAS_POR_SESION, como el examen real).",
                icono = Icons.Filled.Shuffle,
                onClick = { onIniciar(ModoPractica.Aleatoria, dificultad) }
            )
            ModoCard(
                modifier = Modifier.aparece(4),
                titulo = "Repasar falladas",
                detalle = if (falladas == 0) "Aún no tienes preguntas falladas. ¡Bien!" else "$falladas pregunta(s) para repasar.",
                icono = Icons.Filled.History,
                habilitado = falladas > 0,
                onClick = { onIniciar(ModoPractica.Falladas, dificultad) }
            )

            Text(
                text = "Para practicar una unidad específica, ábrela desde Asignaturas.",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    if (eligiendoSimulacro) {
        AlertDialog(
            onDismissRequest = { eligiendoSimulacro = false },
            title = { Text("¿De qué asignatura?") },
            text = {
                Column {
                    TextButton(onClick = { eligiendoSimulacro = false; onSimulacro(0) }, modifier = Modifier.fillMaxWidth()) {
                        Text("Todas las asignaturas", style = MaterialTheme.typography.titleMedium)
                    }
                    asignaturas.forEach { a ->
                        TextButton(
                            onClick = { eligiendoSimulacro = false; onSimulacro(a.id) },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text(a.nombre, style = MaterialTheme.typography.bodyLarge) }
                    }
                }
            },
            confirmButton = {},
            dismissButton = { TextButton(onClick = { eligiendoSimulacro = false }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun ModoCard(
    titulo: String,
    detalle: String,
    icono: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    habilitado: Boolean = true
) {
    TarjetaEsfocar(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (habilitado) 1f else 0.55f),
        onClick = if (habilitado) onClick else null
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Insignia(icono = icono, tamano = 52.dp, activa = habilitado)
            Column(modifier = Modifier.weight(1f).padding(horizontal = 16.dp)) {
                Text(titulo, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = detalle,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                )
            }
            if (habilitado) {
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}
