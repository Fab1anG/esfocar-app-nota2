package com.duoc.esfocar.app.ui.screens.simulacro

import com.duoc.esfocar.app.ui.components.EstadoCargando
import com.duoc.esfocar.app.ui.components.EstadoVacio
import com.duoc.esfocar.app.ui.components.TarjetaEsfocar
import com.duoc.esfocar.app.ui.components.TituloSeccion
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.Role
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.duoc.esfocar.app.data.repository.ResumenSimulacro
import com.duoc.esfocar.app.data.repository.Simulacro
import com.duoc.esfocar.app.data.repository.formatearNota
import com.duoc.esfocar.app.ui.appViewModel
import com.duoc.esfocar.app.ui.components.AssistantMascot
import com.duoc.esfocar.app.ui.components.EsfocarSprite
import com.duoc.esfocar.app.ui.components.EsfocarTopAppBar
import com.duoc.esfocar.app.ui.components.MascotMood
import com.duoc.esfocar.app.ui.theme.errorColor
import com.duoc.esfocar.app.ui.theme.aciertoColor
import com.duoc.esfocar.app.ui.theme.Acierto
import androidx.compose.ui.graphics.Color
import com.duoc.esfocar.app.ui.theme.ErrorRespuesta
import com.duoc.esfocar.app.ui.theme.VerdeCarabineros

@Composable
fun SimulacroScreen(asignaturaId: Int, onBack: () -> Unit) {
    val viewModel = appViewModel(key = "simulacro-$asignaturaId") {
        SimulacroViewModel(asignaturaId, it.simulacroRepository, it.resultadoRepository)
    }
    val estado by viewModel.estado.collectAsState()

    // Salir a mitad del simulacro pide confirmación: se perderían las respuestas.
    val enCurso = !estado.cargando && !estado.terminado && estado.preguntas.isNotEmpty()
    BackHandler(enabled = enCurso) { viewModel.pedirFin(true) }

    Scaffold(
        topBar = {
            EsfocarTopAppBar(
                title = "Simulacro",
                subtitle = if (estado.preguntas.isEmpty()) "Examen cronometrado"
                else "${estado.preguntas.size} preguntas · ${Simulacro.formatearTiempo(estado.totalSegundos)} min",
                onBack = { if (enCurso) viewModel.pedirFin(true) else onBack() }
            )
        },
        bottomBar = {
            // Navegación siempre a la mano, sin desplazarse hasta el final de la pregunta.
            if (enCurso && estado.resumen == null) BarraNavegacion(estado, viewModel)
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            when {
                estado.cargando -> EstadoCargando()
                estado.preguntas.isEmpty() -> EstadoVacio("No hay preguntas para armar el simulacro.", onVolver = onBack)
                estado.resumen != null -> Resultado(
                    estado = estado,
                    resumen = estado.resumen!!,
                    onNuevo = viewModel::reintentar,
                    onVolver = onBack
                )
                else -> Pregunta(estado, viewModel)
            }
        }
    }

    if (estado.confirmandoFin) {
        val sinResponder = estado.preguntas.size - estado.respuestas.size
        AlertDialog(
            onDismissRequest = { viewModel.pedirFin(false) },
            title = { Text("¿Terminar el simulacro?") },
            text = {
                Text(
                    if (sinResponder > 0) "Tienes $sinResponder pregunta(s) sin responder; contarán como incorrectas."
                    else "Ya respondiste todas las preguntas."
                )
            },
            confirmButton = { TextButton(onClick = viewModel::finalizar) { Text("Terminar y ver nota") } },
            dismissButton = { TextButton(onClick = { viewModel.pedirFin(false) }) { Text("Seguir") } }
        )
    }
}

@Composable
private fun Pregunta(estado: SimulacroUiState, viewModel: SimulacroViewModel) {
    val pregunta = estado.actual ?: return
    val elegida = estado.respuestas[pregunta.pregunta.id]
    val total = estado.preguntas.size
    // Rojo en el último sexto del tiempo (máximo 5 minutos), también en simulacros cortos.
    val poco = estado.restante <= minOf(5 * 60, estado.totalSegundos / 6)

    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween,
        modifier = Modifier.fillMaxWidth()) {
        Text(
            text = "Pregunta ${estado.indice + 1} de $total",
            style = MaterialTheme.typography.titleMedium
        )
        Surface(
            shape = CircleShape,
            color = if (poco) ErrorRespuesta else VerdeCarabineros,
            modifier = Modifier.semantics {
                contentDescription = "Tiempo restante ${Simulacro.formatearTiempo(estado.restante)}"
            }
        ) {
            Row(modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Timer, contentDescription = null, tint = Color.White,
                    modifier = Modifier.size(18.dp))
                Text(
                    text = Simulacro.formatearTiempo(estado.restante),
                    style = MaterialTheme.typography.titleMedium,
                    color = Color.White,
                    modifier = Modifier.padding(start = 6.dp)
                )
            }
        }
    }

    LinearProgressIndicator(
        progress = { estado.respuestas.size.toFloat() / total },
        modifier = Modifier.fillMaxWidth()
    )
    Text(
        text = "Respondidas: ${estado.respuestas.size} de $total · sin retroalimentación hasta terminar",
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant
    )

    Navegador(estado, onIr = viewModel::irA)

    Text(text = pregunta.pregunta.enunciado, style = MaterialTheme.typography.titleLarge)
    pregunta.alternativas.forEachIndexed { i, alternativa ->
        Opcion(
            letra = ('A' + i).toString(),
            texto = alternativa.texto,
            seleccionada = elegida == i,
            onClick = { viewModel.responder(i) }
        )
    }

}

@Composable
private fun BarraNavegacion(estado: SimulacroUiState, viewModel: SimulacroViewModel) {
    val total = estado.preguntas.size
    Surface(shadowElevation = 8.dp, color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = { viewModel.irA(estado.indice - 1) },
                    enabled = estado.indice > 0,
                    modifier = Modifier.weight(1f)
                ) { Text("Anterior") }
                if (estado.indice < total - 1) {
                    Button(onClick = { viewModel.irA(estado.indice + 1) }, modifier = Modifier.weight(1f)) { Text("Siguiente") }
                } else {
                    Button(onClick = { viewModel.pedirFin(true) }, modifier = Modifier.weight(1f)) { Text("Finalizar") }
                }
            }
            if (estado.indice < total - 1) {
                TextButton(onClick = { viewModel.pedirFin(true) }, modifier = Modifier.fillMaxWidth()) {
                    Text("Terminar ahora")
                }
            }
        }
    }
}

/** Fila de números para saltar entre preguntas; las respondidas van rellenas. */
@Composable
private fun Navegador(estado: SimulacroUiState, onIr: (Int) -> Unit) {
    val lista = rememberLazyListState()
    LaunchedEffect(estado.indice) { lista.animateScrollToItem((estado.indice - 2).coerceAtLeast(0)) }
    LazyRow(state = lista, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        itemsIndexed(estado.preguntas) { i, p ->
            val respondida = p.pregunta.id in estado.respuestas
            val actual = i == estado.indice
            val estadoTexto = if (respondida) "respondida" else "sin responder"
            Surface(
                shape = CircleShape,
                color = when {
                    respondida -> MaterialTheme.colorScheme.primary
                    else -> MaterialTheme.colorScheme.surface
                },
                border = BorderStroke(
                    if (actual) 3.dp else 1.dp,
                    if (actual) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.outline
                ),
                modifier = Modifier
                    .size(48.dp)
                    .semantics { contentDescription = "Ir a la pregunta ${i + 1}, $estadoTexto" }
                    .clickable { onIr(i) }
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "${i + 1}",
                        style = MaterialTheme.typography.labelLarge,
                        color = if (respondida) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
private fun Opcion(letra: String, texto: String, seleccionada: Boolean, onClick: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (seleccionada) MaterialTheme.colorScheme.primaryContainer
            else MaterialTheme.colorScheme.surface
        ),
        border = BorderStroke(
            if (seleccionada) 2.dp else 1.dp,
            if (seleccionada) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
        ),
        modifier = Modifier.fillMaxWidth().selectable(selected = seleccionada, onClick = onClick, role = Role.RadioButton)
    ) {
        Row(modifier = Modifier.padding(14.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primary, modifier = Modifier.size(32.dp)) {
                Box(contentAlignment = Alignment.Center) {
                    Text(letra, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimary)
                }
            }
            Text(
                text = texto,
                style = MaterialTheme.typography.bodyLarge,
                color = if (seleccionada) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun Resultado(estado: SimulacroUiState, resumen: ResumenSimulacro, onNuevo: () -> Unit, onVolver: () -> Unit) {
    val aprobado = resumen.nota >= 4.0
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        EsfocarSprite(mood = if (aprobado) MascotMood.Acierto else MascotMood.Animo, alto = 160.dp)
        Text(
            text = if (estado.restante == 0) "¡Se acabó el tiempo!" else if (aprobado) "¡Buen simulacro!" else "Sigue practicando",
            style = MaterialTheme.typography.headlineSmall
        )
        TarjetaEsfocar(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(20.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text("Nota", style = MaterialTheme.typography.labelLarge)
                Text(
                    text = formatearNota(resumen.nota),
                    style = MaterialTheme.typography.displayMedium,
                    color = if (aprobado) aciertoColor() else errorColor()
                )
                Text("${resumen.correctas} de ${resumen.total} correctas", style = MaterialTheme.typography.bodyLarge)
                Text(
                    text = "Tiempo usado: ${Simulacro.formatearTiempo(estado.segundosUsados)}" +
                        if (resumen.sinResponder > 0) " · ${resumen.sinResponder} sin responder" else "",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        TituloSeccion("Resultado por asignatura", Modifier.fillMaxWidth())
        resumen.porAsignatura.forEach { a ->
            TarjetaEsfocar(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(a.asignatura, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        Text("${a.correctas}/${a.total}", style = MaterialTheme.typography.titleMedium)
                    }
                    LinearProgressIndicator(
                        progress = { if (a.total == 0) 0f else a.correctas.toFloat() / a.total },
                        color = if (a.correctas * 2 >= a.total) aciertoColor() else errorColor(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }

        val falladas = estado.preguntas.filter { p ->
            val e = estado.respuestas[p.pregunta.id]
            e == null || p.alternativas.getOrNull(e)?.esCorrecta != true
        }
        if (falladas.isNotEmpty()) {
            TituloSeccion("Para repasar (${falladas.size})", Modifier.fillMaxWidth())
            falladas.forEach { p ->
                val correcta = p.alternativas.firstOrNull { it.esCorrecta }
                TarjetaEsfocar(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(p.pregunta.enunciado, style = MaterialTheme.typography.bodyLarge)
                        if (correcta != null) {
                            Text(
                                text = "Correcta: ${correcta.texto}",
                                style = MaterialTheme.typography.labelLarge,
                                color = aciertoColor()
                            )
                            if (correcta.retroalimentacion.isNotBlank()) {
                                Text(
                                    text = correcta.retroalimentacion,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }
        }

        Button(onClick = onNuevo, modifier = Modifier.fillMaxWidth()) { Text("Nuevo simulacro") }
        OutlinedButton(onClick = onVolver, modifier = Modifier.fillMaxWidth()) { Text("Volver") }
    }
}
