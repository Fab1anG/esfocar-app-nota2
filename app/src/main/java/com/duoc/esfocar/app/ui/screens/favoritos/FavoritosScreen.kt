package com.duoc.esfocar.app.ui.screens.favoritos

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.duoc.esfocar.app.ui.appViewModel
import com.duoc.esfocar.app.ui.components.EstadoCargando
import com.duoc.esfocar.app.ui.components.EstadoVacio
import com.duoc.esfocar.app.ui.components.AssistantMascot
import com.duoc.esfocar.app.ui.components.EsfocarTopAppBar
import com.duoc.esfocar.app.ui.components.MascotMood
import com.duoc.esfocar.app.ui.components.TarjetaContenido
import com.duoc.esfocar.app.ui.components.aparece

@Composable
fun FavoritosScreen(onBack: () -> Unit, onAbrirUnidad: (Int) -> Unit, onExplorar: () -> Unit = {}) {
    val viewModel = appViewModel { FavoritosViewModel(it.anotacionRepository) }
    val guardados by viewModel.guardados.collectAsState()

    Scaffold(
        topBar = { EsfocarTopAppBar(title = "Favoritos y notas", subtitle = "Para repasar después", onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val lista = guardados
            when {
                lista == null -> EstadoCargando()
                lista.isEmpty() -> EstadoVacio(
                    mensaje = "Aún no guardas nada. Toca la estrella o el lápiz en cualquier contenido para " +
                        "marcarlo como favorito o escribir una nota.",
                    accion = "Explorar contenidos",
                    onAccion = onExplorar
                )
                else -> lista.forEachIndexed { indice, g ->
                    TarjetaContenido(
                        modifier = Modifier.aparece(indice),
                        titulo = g.titulo,
                        subtitulo = "${g.asignatura} · ${g.unidad}",
                        texto = g.texto,
                        favorito = g.favorito,
                        nota = g.nota,
                        onFavorito = { viewModel.alternarFavorito(g.contenidoId) },
                        onGuardarNota = { viewModel.guardarNota(g.contenidoId, it) }
                    )
                    TextButton(onClick = { onAbrirUnidad(g.unidadId) }, modifier = Modifier.fillMaxWidth()) {
                        Text("Abrir la unidad")
                    }
                }
            }
        }
    }
}
