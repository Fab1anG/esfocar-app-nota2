package com.duoc.esfocar.app.ui.screens.buscar

import com.duoc.esfocar.app.ui.components.EstadoVacio
import com.duoc.esfocar.app.ui.components.TarjetaEsfocar
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import com.duoc.esfocar.app.data.local.relation.ItemBuscable
import com.duoc.esfocar.app.data.repository.Buscador
import com.duoc.esfocar.app.ui.appViewModel
import com.duoc.esfocar.app.ui.components.AssistantMascot
import com.duoc.esfocar.app.ui.components.EsfocarTopAppBar
import com.duoc.esfocar.app.ui.components.MascotMood

@Composable
fun BuscarScreen(onBack: () -> Unit, onAbrirUnidad: (Int) -> Unit) {
    val viewModel = appViewModel { BuscarViewModel(it.busquedaRepository) }
    val consulta by viewModel.consulta.collectAsState()
    val resultados by viewModel.resultados.collectAsState()
    val foco = remember { FocusRequester() }
    LaunchedEffect(Unit) { foco.requestFocus() }

    Scaffold(
        topBar = { EsfocarTopAppBar(title = "Buscar", subtitle = "En todo el contenido", onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier.fillMaxSize().padding(padding).padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = consulta,
                onValueChange = viewModel::cambiarConsulta,
                label = { Text("¿Qué quieres repasar?") },
                leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
                trailingIcon = {
                    if (consulta.isNotEmpty()) {
                        IconButton(onClick = { viewModel.cambiarConsulta("") }) {
                            Icon(Icons.Filled.Clear, contentDescription = "Borrar búsqueda")
                        }
                    }
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp).focusRequester(foco)
            )

            val busco = consulta.trim().length >= Buscador.MINIMO_CARACTERES
            when {
                !busco -> AssistantMascot(
                    mood = MascotMood.Neutral,
                    mensaje = "Escribe al menos ${Buscador.MINIMO_CARACTERES} letras. Busco en contenidos, preguntas y casos."
                )
                resultados.isEmpty() -> EstadoVacio("No encontré nada para \"${consulta.trim()}\". Prueba con otra palabra.")
                else -> {
                    Text(
                        text = "${resultados.size} resultado(s)",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(resultados) { Resultado(it, consulta) { onAbrirUnidad(it.unidadId) } }
                    }
                }
            }
        }
    }
}

@Composable
private fun Resultado(item: ItemBuscable, consulta: String, onClick: () -> Unit) {
    val tipo = when (item.tipo) {
        "pregunta" -> "Pregunta"
        "caso" -> "Caso"
        else -> "Contenido"
    }
    TarjetaEsfocar(modifier = Modifier.fillMaxWidth(), onClick = onClick) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.secondaryContainer) {
                Text(
                    text = tipo,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSecondaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 2.dp)
                )
            }
            Text(text = item.titulo, style = MaterialTheme.typography.titleMedium, maxLines = 2)
            if (item.tipo != "pregunta") {
                Text(
                    text = Buscador.extracto(item.texto, consulta),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 3
                )
            }
            Text(
                text = "${item.asignatura} · ${item.unidad}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}
