package com.duoc.esfocar.app.ui.screens.trivia

import com.duoc.esfocar.app.ui.Validacion
import com.duoc.esfocar.app.data.repository.MOTIVOS_REPORTE
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.FilterChip
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.duoc.esfocar.app.data.repository.ModoPractica
import com.duoc.esfocar.app.data.repository.formatearNota
import com.duoc.esfocar.app.ui.appViewModel
import com.duoc.esfocar.app.ui.components.EstadoVacio
import com.duoc.esfocar.app.ui.components.AssistantMascot
import com.duoc.esfocar.app.ui.components.EsfocarSprite
import com.duoc.esfocar.app.ui.components.MascotaCompacta
import com.duoc.esfocar.app.ui.components.EsfocarTopAppBar
import com.duoc.esfocar.app.ui.components.MascotMood
import com.duoc.esfocar.app.ui.theme.errorColor
import com.duoc.esfocar.app.ui.theme.aciertoColor
import com.duoc.esfocar.app.ui.theme.Acierto
import com.duoc.esfocar.app.ui.theme.ErrorRespuesta

@Composable
fun TriviaScreen(
    modo: ModoPractica,
    unidadId: Int,
    dificultad: String?,
    onBack: () -> Unit
) {
    val viewModel = appViewModel(key = "trivia-${modo.clave}-$unidadId-$dificultad") {
        TriviaViewModel(
            modo, unidadId, dificultad, it.catalogoRepository, it.practicaRepository,
            it.resultadoRepository, it.reporteRepository
        )
    }
    val estado by viewModel.estado.collectAsState()

    // Si ya respondió algo y no terminó, salir pide confirmación (el avance de la sesión se pierde).
    val haAvanzado = !estado.cargando && !estado.terminado && estado.preguntas.isNotEmpty() &&
        (estado.indice > 0 || estado.seleccionada != null)
    var confirmandoSalida by remember { mutableStateOf(false) }
    val salir = { if (haAvanzado) confirmandoSalida = true else onBack() }
    BackHandler(enabled = haAvanzado) { confirmandoSalida = true }

    val respondida = estado.seleccionada != null && !estado.terminado
    var reportando by remember { mutableStateOf(false) }

    Scaffold(
        topBar = { EsfocarTopAppBar(title = estado.titulo, subtitle = estado.subtitulo, onBack = salir) },
        bottomBar = {
            // El botón queda siempre a la mano, sin tener que desplazarse hasta el final.
            AnimatedVisibility(
                visible = respondida,
                enter = slideInVertically { it } + fadeIn(),
                exit = slideOutVertically { it } + fadeOut()
            ) {
                Surface(shadowElevation = 8.dp, color = MaterialTheme.colorScheme.surfaceContainerLow) {
                    Button(
                        onClick = viewModel::siguiente,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp)
                    ) {
                        Text(if (estado.indice < estado.preguntas.lastIndex) "Siguiente" else "Ver resultado")
                    }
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
            when {
                estado.cargando -> Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }

                estado.preguntas.isEmpty() -> SinPreguntas(modo, onBack)

                estado.terminado -> Resultado(estado, onReintentar = viewModel::reintentar, onVolver = onBack)

                else -> {
                    Pregunta(estado, viewModel::responder)
                    if (respondida) {
                        TextButton(onClick = { reportando = true }, modifier = Modifier.align(Alignment.End)) {
                            Text("Reportar un error en esta pregunta")
                        }
                    }
                }
            }
        }
    }

    if (reportando) {
        DialogoReporte(
            onEnviar = { motivo, comentario ->
                viewModel.reportar(motivo, comentario)
                reportando = false
            },
            onCerrar = { reportando = false }
        )
    }

    if (confirmandoSalida) {
        AlertDialog(
            onDismissRequest = { confirmandoSalida = false },
            title = { Text("¿Salir de la práctica?") },
            text = { Text("Tus respuestas ya quedaron guardadas, pero esta sesión se cerrará y la nota final no se mostrará.") },
            confirmButton = { TextButton(onClick = { confirmandoSalida = false; onBack() }) { Text("Salir") } },
            dismissButton = { TextButton(onClick = { confirmandoSalida = false }) { Text("Seguir practicando") } }
        )
    }
}

@Composable
private fun SinPreguntas(modo: ModoPractica, onBack: () -> Unit) {
    EstadoVacio(
        mensaje = when (modo) {
            ModoPractica.Falladas -> "¡Excelente! No tienes preguntas falladas para repasar."
            ModoPractica.Espaciado -> "¡Al día! No tienes repasos pendientes por ahora. Las preguntas falladas vuelven a los 1, 3 y 7 días."
            else -> "No encontré preguntas con ese filtro."
        },
        onVolver = onBack
    )
}

@Composable
private fun Pregunta(
    estado: TriviaUiState,
    onResponder: (Int) -> Unit
) {
    val pregunta = estado.preguntaActual ?: return
    val alternativas = pregunta.alternativas
    val seleccionada = estado.seleccionada
    val respondida = seleccionada != null
    val total = estado.preguntas.size
    val acerto = respondida && alternativas[seleccionada!!].esCorrecta
    val mood = when {
        !respondida -> MascotMood.Neutral
        acerto -> MascotMood.Acierto
        else -> MascotMood.Error
    }

    val haptico = LocalHapticFeedback.current
    LaunchedEffect(seleccionada, pregunta.pregunta.id) {
        if (seleccionada != null) {
            haptico.performHapticFeedback(if (acerto) HapticFeedbackType.LongPress else HapticFeedbackType.TextHandleMove)
        }
    }

    // Progreso animado y contador, arriba del todo: lo primero que se ve es la pregunta.
    val avance by animateFloatAsState(
        targetValue = (estado.indice + if (respondida) 1 else 0).toFloat() / total,
        animationSpec = tween(400),
        label = "avance"
    )
    LinearProgressIndicator(
        progress = { avance },
        color = MaterialTheme.colorScheme.secondary,
        trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f),
        modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape)
    )
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = "Pregunta ${estado.indice + 1} de $total",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
        )
        Surface(shape = CircleShape, color = MaterialTheme.colorScheme.secondaryContainer) {
            Text(
                text = pregunta.pregunta.dificultad,
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
            )
        }
    }

    AnimatedContent(
        targetState = pregunta.pregunta.id,
        transitionSpec = {
            (slideInHorizontally(tween(260)) { it / 4 } + fadeIn(tween(260))) togetherWith
                (slideOutHorizontally(tween(200)) { -it / 4 } + fadeOut(tween(200)))
        },
        label = "pregunta"
    ) { _ ->
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text(text = pregunta.pregunta.enunciado, style = MaterialTheme.typography.titleLarge)

            alternativas.forEachIndexed { i, alternativa ->
                Alternativa(
                    texto = alternativa.texto,
                    retroalimentacion = alternativa.retroalimentacion,
                    letra = ('A' + i).toString(),
                    respondida = respondida,
                    esCorrecta = alternativa.esCorrecta,
                    esSeleccionada = seleccionada == i,
                    onClick = { onResponder(i) }
                )
            }
        }
    }

    // Esfocarito pasa abajo y en pequeño: acompaña, pero ya no empuja la pregunta fuera de la vista.
    MascotaCompacta(mood)
}

/** Alternativa de respuesta con color y retroalimentación inmediata (también la usa el caso). */
@Composable
fun Alternativa(
    texto: String,
    retroalimentacion: String,
    letra: String,
    respondida: Boolean,
    esCorrecta: Boolean,
    esSeleccionada: Boolean,
    onClick: () -> Unit
) {
    val destino = when {
        !respondida -> MaterialTheme.colorScheme.surface
        esCorrecta -> Acierto.copy(alpha = 0.16f)
        esSeleccionada -> ErrorRespuesta.copy(alpha = 0.16f)
        else -> MaterialTheme.colorScheme.surface
    }
    val fondo by animateColorAsState(destino, tween(250), label = "fondo")
    val borde = when {
        respondida && esCorrecta -> aciertoColor()
        respondida && esSeleccionada -> errorColor()
        else -> MaterialTheme.colorScheme.outline.copy(alpha = 0.35f)
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = fondo),
        border = BorderStroke(if (respondida && (esCorrecta || esSeleccionada)) 2.dp else 1.dp, borde),
        modifier = Modifier
            .fillMaxWidth()
            .selectable(
                selected = esSeleccionada,
                enabled = !respondida,
                role = Role.RadioButton,
                onClick = onClick
            )
            .semantics(mergeDescendants = true) {
                if (respondida) {
                    stateDescription = when {
                        esCorrecta -> "Respuesta correcta"
                        esSeleccionada -> "Respuesta incorrecta"
                        else -> ""
                    }
                }
            }
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.Top,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.primaryContainer,
                modifier = Modifier.size(32.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(letra, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onPrimaryContainer)
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(text = texto, style = MaterialTheme.typography.bodyLarge)
                if (respondida && (esSeleccionada || esCorrecta)) {
                    Text(
                        text = retroalimentacion,
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(top = 6.dp)
                    )
                }
            }
            if (respondida && esCorrecta) {
                Icon(Icons.Filled.CheckCircle, contentDescription = "Correcta", tint = aciertoColor())
            } else if (respondida && esSeleccionada) {
                Icon(Icons.Filled.Cancel, contentDescription = "Incorrecta", tint = errorColor())
            }
        }
    }
}

@Composable
private fun Resultado(estado: TriviaUiState, onReintentar: () -> Unit, onVolver: () -> Unit) {
    val aprobado = estado.nota >= 4.0
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        EsfocarSprite(mood = if (aprobado) MascotMood.Acierto else MascotMood.Animo, alto = 180.dp)
        Text(
            text = if (aprobado) "¡Buen trabajo!" else "Sigue practicando",
            style = MaterialTheme.typography.headlineSmall
        )
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier.padding(20.dp).fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text("Nota", style = MaterialTheme.typography.labelLarge)
                Text(
                    text = formatearNota(estado.nota),
                    style = MaterialTheme.typography.displayMedium,
                    color = if (aprobado) aciertoColor() else errorColor()
                )
                Text(
                    text = "${estado.aciertos} de ${estado.preguntas.size} correctas",
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
        if (estado.falladas.isNotEmpty()) {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Para repasar", style = MaterialTheme.typography.titleMedium)
                    estado.falladas.forEach { enunciado ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Icon(Icons.Filled.Cancel, contentDescription = null, tint = errorColor(), modifier = Modifier.size(20.dp))
                            Text(enunciado, style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                    Text(
                        "Quedaron guardadas en \"Repasar falladas\" y volverán en tu repaso del día.",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                    )
                }
            }
        }
        Button(onClick = onReintentar, modifier = Modifier.fillMaxWidth()) { Text("Intentar de nuevo") }
        OutlinedButton(onClick = onVolver, modifier = Modifier.fillMaxWidth()) { Text("Volver") }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DialogoReporte(onEnviar: (String, String) -> Unit, onCerrar: () -> Unit) {
    var motivo by remember { mutableStateOf(MOTIVOS_REPORTE.first()) }
    var comentario by remember { mutableStateOf("") }
    val error = Validacion.comentarioReporte(motivo, comentario)
    // El error aparece al escribir; con "Otro" vacío el rótulo ya dice que es obligatorio.
    val errorComentario = error.takeIf { comentario.isNotEmpty() }
    AlertDialog(
        onDismissRequest = onCerrar,
        title = { Text("Reportar un error") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    MOTIVOS_REPORTE.forEach {
                        FilterChip(selected = motivo == it, onClick = { motivo = it }, label = { Text(it) })
                    }
                }
                OutlinedTextField(
                    value = comentario,
                    onValueChange = { comentario = it.take(Validacion.COMENTARIO_MAX + 1) },
                    label = { Text(if (motivo == "Otro") "Comentario (obligatorio)" else "Comentario (opcional)") },
                    isError = errorComentario != null,
                    supportingText = { Text(errorComentario ?: "${comentario.trim().length}/${Validacion.COMENTARIO_MAX}") },
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    "Se guarda solo en tu teléfono. Puedes compartirlo desde Ajustes.",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        confirmButton = { TextButton(onClick = { onEnviar(motivo, comentario) }, enabled = error == null) { Text("Guardar reporte") } },
        dismissButton = { TextButton(onClick = onCerrar) { Text("Cancelar") } }
    )
}
