package com.duoc.esfocar.app.ui.screens.asistente

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.FilledTonalButton
import com.duoc.esfocar.app.ui.theme.Espaciado
import com.duoc.esfocar.app.ui.theme.Formas
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.duoc.esfocar.app.ui.appViewModel
import com.duoc.esfocar.app.ui.components.EsfocarTopAppBar
import com.duoc.esfocar.app.ui.components.EsfocarSprite
import com.duoc.esfocar.app.ui.components.MascotAvatar
import com.duoc.esfocar.app.ui.components.MascotMood
import com.duoc.esfocar.app.ui.screens.trivia.Alternativa

@Composable
fun AsistenteScreen(
    onBack: () -> Unit,
    onAbrirUnidad: (Int) -> Unit,
    onVerProgreso: () -> Unit,
    onRepasarFalladas: () -> Unit
) {
    val viewModel = appViewModel(key = "asistente") {
        AsistenteViewModel(it.catalogoRepository, it.practicaRepository, it.resultadoRepository)
    }
    val estado by viewModel.estado.collectAsState()
    val lista = rememberLazyListState()
    var texto by rememberSaveable { mutableStateOf("") }

    LaunchedEffect(estado.mensajes.size, estado.escribiendo) {
        val total = estado.mensajes.size + if (estado.escribiendo) 1 else 0
        if (total > 0) lista.animateScrollToItem(total - 1)
    }

    fun ejecutar(accion: AccionAsistente) {
        when (accion) {
            is AccionAsistente.AbrirUnidad -> onAbrirUnidad(accion.unidadId)
            AccionAsistente.VerProgreso -> onVerProgreso()
            AccionAsistente.RepasarFalladas -> onRepasarFalladas()
            AccionAsistente.Preguntame -> viewModel.ejecutar(accion)
        }
    }

    fun enviar() {
        viewModel.enviar(texto)
        texto = ""
    }

    Scaffold(
        topBar = {
            EsfocarTopAppBar(
                title = "Esfocarito",
                subtitle = "Asistente de repaso · sin conexión",
                onBack = onBack
            )
        },
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.surface, tonalElevation = 3.dp, shadowElevation = 6.dp) {
                Column(
                    modifier = Modifier
                        .imePadding()
                        .padding(vertical = Espaciado.s),
                    verticalArrangement = Arrangement.spacedBy(Espaciado.xs)
                ) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = Espaciado.m),
                        horizontalArrangement = Arrangement.spacedBy(Espaciado.s)
                    ) {
                        items(AsistenteEngine.SUGERENCIAS) { sugerencia ->
                            BotonSugerencia(sugerencia, enabled = !estado.escribiendo) { viewModel.enviar(sugerencia) }
                        }
                    }
                    Row(
                        modifier = Modifier.padding(horizontal = Espaciado.m),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Espaciado.s)
                    ) {
                        OutlinedTextField(
                            value = texto,
                            onValueChange = { texto = it },
                            placeholder = { Text("Escribe tu consulta…") },
                            singleLine = true,
                            shape = Formas.campo,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                            keyboardActions = KeyboardActions(onSend = { enviar() }),
                            modifier = Modifier.weight(1f)
                        )
                        FilledIconButton(
                            onClick = ::enviar,
                            enabled = texto.isNotBlank() && !estado.escribiendo,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Enviar")
                        }
                    }
                }
            }
        }
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding)) {
            EncabezadoMascota(estado.mood)
            LazyColumn(
                state = lista,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(estado.mensajes, key = { it.id }) { mensaje ->
                    when (mensaje) {
                        is MensajeChat.Usuario -> BurbujaUsuario(mensaje.texto)
                        is MensajeChat.Asistente -> BurbujaAsistente(mensaje, estado.mood, ::ejecutar)
                        is MensajeChat.Quiz -> BurbujaQuiz(mensaje) { viewModel.responderQuiz(mensaje.id, it) }
                    }
                }
                if (estado.escribiendo) {
                    item(key = "escribiendo") {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            MascotAvatar(mood = MascotMood.Pensando)
                            Text(
                                "Esfocarito está pensando…",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }
}

/** Esfocarito de cuerpo entero a la izquierda; su pose refleja lo último que dijo. */
@Composable
private fun EncabezadoMascota(mood: MascotMood) {
    Surface(color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            EsfocarSprite(mood = mood, alto = 88.dp)
            Text(
                text = "Pregúntame por el contenido, tu progreso o pídeme que te tome una pregunta.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
        }
    }
}

/** Sugerencia rápida como botón (objetivo táctil de 48 dp). */
@Composable
private fun BotonSugerencia(texto: String, enabled: Boolean = true, onClick: () -> Unit) {
    FilledTonalButton(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
        modifier = Modifier.heightIn(min = 48.dp)
    ) {
        Text(texto, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
private fun BurbujaUsuario(texto: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
        Surface(
            shape = Formas.burbujaUsuario,
            color = MaterialTheme.colorScheme.primary,
            shadowElevation = 1.dp,
            modifier = Modifier.widthIn(max = 320.dp)
        ) {
            Text(
                text = texto,
                color = MaterialTheme.colorScheme.onPrimary,
                style = MaterialTheme.typography.bodyLarge,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun BurbujaAsistente(
    mensaje: MensajeChat.Asistente,
    mood: MascotMood,
    onAccion: (AccionAsistente) -> Unit
) {
    Row(horizontalArrangement = Arrangement.spacedBy(Espaciado.s), verticalAlignment = Alignment.Top) {
        MascotAvatar(mood = if (mensaje.acciones.isEmpty()) MascotMood.Neutral else mood)
        Column(
            modifier = Modifier.weight(1f, fill = false),
            verticalArrangement = Arrangement.spacedBy(Espaciado.s)
        ) {
            Surface(
                shape = Formas.burbujaAsistente,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                shadowElevation = 1.dp,
                modifier = Modifier.widthIn(max = 340.dp)
            ) {
                SelectionContainer {
                    Text(
                        text = mensaje.texto,
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }
            }
            if (mensaje.acciones.isNotEmpty()) {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(Espaciado.s),
                    verticalArrangement = Arrangement.spacedBy(Espaciado.xs)
                ) {
                    mensaje.acciones.forEach { accion -> BotonSugerencia(accion.etiqueta) { onAccion(accion) } }
                }
            }
        }
    }
}

@Composable
private fun BurbujaQuiz(mensaje: MensajeChat.Quiz, onResponder: (Int) -> Unit) {
    val respondida = mensaje.seleccion != null
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(mensaje.pregunta.pregunta.enunciado, style = MaterialTheme.typography.titleMedium)
            mensaje.pregunta.alternativas.forEachIndexed { i, alt ->
                Alternativa(
                    texto = alt.texto,
                    retroalimentacion = alt.retroalimentacion,
                    letra = ('A' + i).toString(),
                    respondida = respondida,
                    esCorrecta = alt.esCorrecta,
                    esSeleccionada = mensaje.seleccion == i,
                    onClick = { onResponder(i) }
                )
            }
        }
    }
}
