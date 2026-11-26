package com.duoc.esfocar.app.ui.screens.asignaturas

import androidx.compose.foundation.clickable
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.text.font.FontWeight
import com.duoc.esfocar.app.ui.components.TarjetaEsfocar
import com.duoc.esfocar.app.ui.components.aparece
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.Card
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.duoc.esfocar.app.ui.components.EsfocarTopAppBar
import com.duoc.esfocar.app.ui.components.FictitiousDataNotice
import com.duoc.esfocar.app.data.repository.formatearNota
import com.duoc.esfocar.app.ui.appViewModel

@Composable
fun AsignaturasScreen(onUnidadClick: (Int) -> Unit) {
    val viewModel = appViewModel { AsignaturasViewModel(it.catalogoRepository, it.resultadoRepository) }
    val asignaturas by viewModel.asignaturas.collectAsState()

    Scaffold(
        topBar = { EsfocarTopAppBar(title = "Asignaturas", subtitle = "Elige una unidad") }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            asignaturas.forEachIndexed { i, asignatura ->
                AsignaturaCard(
                    asignatura = asignatura,
                    inicialmenteAbierta = i == 0,
                    onUnidadClick = onUnidadClick,
                    modifier = Modifier.aparece(i)
                )
            }
            FictitiousDataNotice(modifier = Modifier.aparece(asignaturas.size))
            Spacer(Modifier.height(64.dp)) // la burbuja del asistente no tapa la última tarjeta
        }
    }
}

@Composable
private fun AsignaturaCard(
    asignatura: AsignaturaUi,
    inicialmenteAbierta: Boolean,
    onUnidadClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val datos = asignatura.contenido.asignatura
    val progreso = asignatura.progreso?.progreso ?: 0f
    val nota = asignatura.progreso?.nota
    var abierta by rememberSaveable(datos.nombre) { mutableStateOf(inicialmenteAbierta) }
    val giro by animateFloatAsState(if (abierta) 180f else 0f, tween(250), label = "giro")
    val progresoAnimado by animateFloatAsState(progreso, tween(700), label = "progreso")

    TarjetaEsfocar(modifier = modifier.fillMaxWidth()) {
        Column {
            // Cabecera: toda la fila abre o cierra la lista de unidades.
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(
                        onClickLabel = if (abierta) "Ocultar unidades" else "Mostrar unidades"
                    ) { abierta = !abierta }
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.size(60.dp)) {
                    CircularProgressIndicator(
                        progress = { progresoAnimado },
                        modifier = Modifier.fillMaxSize(),
                        strokeWidth = 5.dp,
                        color = MaterialTheme.colorScheme.secondary,
                        trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                    )
                    Text(
                        text = "${(progreso * 100).toInt()}%",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
                Column(modifier = Modifier.weight(1f).padding(horizontal = 14.dp)) {
                    Text(text = datos.nombre, style = MaterialTheme.typography.titleMedium)
                    Text(
                        text = datos.descripcion,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
                        maxLines = 2
                    )
                    Text(
                        text = nota?.let { "Nota ${formatearNota(it)}" } ?: "Sin nota aún",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                Icon(
                    imageVector = Icons.Filled.ExpandMore,
                    contentDescription = if (abierta) "Ocultar unidades" else "Mostrar unidades",
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.rotate(giro)
                )
            }

            AnimatedVisibility(visible = abierta, enter = expandVertically() + fadeIn(), exit = shrinkVertically() + fadeOut()) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceContainer)
                        .padding(vertical = 6.dp)
                ) {
                    asignatura.contenido.unidades.forEachIndexed { i, unidad ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onUnidadClick(unidad.id) }
                                .padding(horizontal = 16.dp, vertical = 12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(30.dp)
                                    .clip(CircleShape)
                                    .background(MaterialTheme.colorScheme.primaryContainer),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "${i + 1}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                            Text(
                                text = unidad.nombre,
                                style = MaterialTheme.typography.bodyLarge,
                                modifier = Modifier.weight(1f).padding(horizontal = 12.dp)
                            )
                            Icon(
                                imageVector = Icons.Filled.ChevronRight,
                                contentDescription = "Abrir unidad",
                                tint = MaterialTheme.colorScheme.secondary
                            )
                        }
                    }
                }
            }
        }
    }
}
