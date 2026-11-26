package com.duoc.esfocar.app.ui.screens.contenido

import com.duoc.esfocar.app.ui.components.EstadoCargando
import com.duoc.esfocar.app.ui.components.EstadoVacio
import com.duoc.esfocar.app.ui.components.aparece
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.duoc.esfocar.app.ui.components.EsfocarTopAppBar
import com.duoc.esfocar.app.ui.components.FictitiousDataNotice
import com.duoc.esfocar.app.ui.components.TarjetaContenido
import com.duoc.esfocar.app.ui.appViewModel

@Composable
fun ContenidoScreen(
    unidadId: Int,
    onBack: () -> Unit,
    onPracticar: () -> Unit,
    onAnalizarCaso: (Int) -> Unit
) {
    val viewModel = appViewModel(key = "contenido$unidadId") {
        ContenidoViewModel(unidadId, it.catalogoRepository, it.anotacionRepository)
    }
    val estado by viewModel.estado.collectAsState()
    val unidad = estado?.unidad

    Scaffold(
        topBar = {
            EsfocarTopAppBar(
                title = unidad?.nombre ?: "Contenido",
                subtitle = unidad?.asignatura,
                onBack = onBack
            )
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
            val datos = estado
            if (datos == null) {
                EstadoCargando()
                return@Column
            }
            if (unidad == null) {
                EstadoVacio("No se encontró la unidad solicitada.", onVolver = onBack)
                return@Column
            }

            datos.contenidos.forEachIndexed { indice, contenido ->
                val anotacion = datos.anotaciones[contenido.id]
                TarjetaContenido(
                    modifier = Modifier.aparece(indice),
                    titulo = contenido.titulo,
                    texto = contenido.texto,
                    fuente = contenido.fuente,
                    favorito = anotacion?.favorito == true,
                    nota = anotacion?.nota.orEmpty(),
                    onFavorito = { viewModel.alternarFavorito(contenido.id) },
                    onGuardarNota = { viewModel.guardarNota(contenido.id, it) }
                )
            }

            if (datos.totalPreguntas > 0) {
                Button(
                    onClick = onPracticar,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Practicar trivia (${datos.totalPreguntas} preguntas)")
                }
            }

            datos.casos.forEach { caso ->
                OutlinedButton(
                    onClick = { onAnalizarCaso(caso.id) },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Analizar caso: ${caso.titulo.removePrefix("Situación: ")}")
                }
            }
            SaberMasCard(temaInicial = unidad.nombre)
            FictitiousDataNotice()
            Spacer(Modifier.height(64.dp)) // la burbuja del asistente no tapa los botones
        }
    }
}
