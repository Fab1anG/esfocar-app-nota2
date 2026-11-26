package com.duoc.esfocar.app.ui.screens.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import com.duoc.esfocar.app.ui.components.Insignia
import com.duoc.esfocar.app.ui.components.TarjetaEsfocar
import com.duoc.esfocar.app.ui.components.TituloSeccion
import com.duoc.esfocar.app.ui.components.aparece
import com.duoc.esfocar.app.ui.theme.TextoSobreDorado
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.EventRepeat
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.duoc.esfocar.app.ui.appViewModel
import com.duoc.esfocar.app.ui.components.EsfocarSprite
import com.duoc.esfocar.app.ui.components.InsigniaGrado
import com.duoc.esfocar.app.ui.components.LocalNivel
import com.duoc.esfocar.app.ui.components.EsfocarTopAppBar
import com.duoc.esfocar.app.ui.components.FictitiousDataNotice
import com.duoc.esfocar.app.ui.components.MascotMood
import com.duoc.esfocar.app.ui.components.TarjetaConstancia
import com.duoc.esfocar.app.ui.theme.DoradoClaro
import com.duoc.esfocar.app.ui.theme.DoradoEscudo
import com.duoc.esfocar.app.ui.theme.VerdeCarabineros
import com.duoc.esfocar.app.ui.theme.VerdeCarabinerosOscuro

@Composable
fun HomeScreen(
    onAsignaturas: () -> Unit,
    onPracticar: () -> Unit,
    onProgreso: () -> Unit,
    onAsistente: () -> Unit,
    onRepasarFalladas: () -> Unit,
    onRepasoDelDia: () -> Unit,
    onFavoritos: () -> Unit,
    onBuscar: () -> Unit,
    onAjustes: () -> Unit
) {
    val viewModel = appViewModel {
        HomeViewModel(it.resultadoRepository, it.practicaRepository, it.syncRepository, it.preferencias)
    }
    val progresoGeneral by viewModel.progresoGeneral.collectAsState()
    val falladas by viewModel.falladas.collectAsState()
    val estudio by viewModel.estudio.collectAsState()
    val nombre by viewModel.nombre.collectAsState()
    val paraRepasar by viewModel.paraRepasar.collectAsState()
    val sync by viewModel.syncEstado.collectAsState()

    Scaffold(
        topBar = {
            EsfocarTopAppBar(
                title = "ESFOCAR",
                subtitle = "Repaso y autoevaluación",
                actions = {
                    IconButton(onClick = onBuscar) { Icon(Icons.Filled.Search, contentDescription = "Buscar en el contenido") }
                    IconButton(onClick = onAjustes) { Icon(Icons.Filled.Settings, contentDescription = "Ajustes") }
                }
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
            Hero(nombre, estudio?.mensajeMotivacional(), progresoGeneral, if (estudio?.metaCumplida == true) MascotMood.Acierto else MascotMood.Saludo,
                modifier = Modifier.aparece(0))

            estudio?.let { TarjetaConstancia(it, modifier = Modifier.aparece(1)) }

            // Una sola acción principal: lo que más conviene hacer ahora.
            val (ctaTitulo, ctaDetalle, ctaAccion) = when {
                paraRepasar > 0 -> Triple("Hacer el repaso del día", "$paraRepasar pregunta(s) que ya toca repasar", onRepasoDelDia)
                falladas > 0 -> Triple("Repasar lo que fallaste", "$falladas pregunta(s) por reforzar", onRepasarFalladas)
                else -> Triple("Continuar estudiando", "Una práctica rápida para mantener tu racha", onPracticar)
            }
            AccionPrincipal(ctaTitulo, ctaDetalle, ctaAccion, modifier = Modifier.aparece(2))

            if (paraRepasar > 0 && falladas > 0) {
                AvisoCard(
                    titulo = "Repasar falladas",
                    detalle = "$falladas pregunta(s) por reforzar",
                    icono = Icons.Filled.History,
                    onClick = onRepasarFalladas,
                    modifier = Modifier.aparece(3)
                )
            }

            TituloSeccion("Explora", modifier = Modifier.aparece(3))

            Row(
                modifier = Modifier.height(IntrinsicSize.Min).aparece(4),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AccesoTile("Asignaturas", "Unidades y contenidos", Icons.Filled.School, onAsignaturas, Modifier.weight(1f).fillMaxHeight())
                AccesoTile("Practicar", "Trivia, simulacro y más", Icons.Filled.Quiz, onPracticar, Modifier.weight(1f).fillMaxHeight())
            }
            Row(
                modifier = Modifier.height(IntrinsicSize.Min).aparece(5),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                AccesoTile("Favoritos", "Tus notas y guardados", Icons.Filled.Star, onFavoritos, Modifier.weight(1f).fillMaxHeight())
                AccesoTile("Esfocarito", "Tu asistente de estudio", Icons.Filled.ChatBubble, onAsistente, Modifier.weight(1f).fillMaxHeight())
            }

            SyncCard(
                estado = sync,
                onSincronizar = viewModel::sincronizar,
                modifier = Modifier.aparece(6)
            )

            FictitiousDataNotice(modifier = Modifier.aparece(7))
        }
    }
}

/** Tarjeta de bienvenida con degradado institucional, avance general y Esfocarito saludando. */
@Composable
private fun Hero(nombre: String, mensaje: String?, progresoGeneral: Float, mood: MascotMood, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .background(Brush.linearGradient(listOf(VerdeCarabineros, VerdeCarabinerosOscuro)))
    ) {
        Row(
            modifier = Modifier.padding(start = 20.dp, top = 20.dp, end = 8.dp, bottom = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = if (nombre.isBlank()) "Hola, estudiante" else "Hola, $nombre",
                    style = MaterialTheme.typography.headlineSmall,
                    color = Color.White
                )
                Text(
                    text = mensaje ?: "El estudio y la autoevaluación funcionan sin conexión.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.85f)
                )
                Spacer8()
                Text(
                    text = "${(progresoGeneral * 100).toInt()}%",
                    style = MaterialTheme.typography.displaySmall,
                    color = DoradoClaro
                )
                Text(
                    text = "de avance general",
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White.copy(alpha = 0.85f)
                )
                Row(verticalAlignment = Alignment.CenterVertically) {
                    LinearProgressIndicator(
                        progress = { progresoGeneral },
                        color = DoradoEscudo,
                        trackColor = Color.White.copy(alpha = 0.25f),
                        modifier = Modifier.weight(1f)
                    )
                    InsigniaGrado(LocalNivel.current, tamano = 28.dp, modifier = Modifier.padding(start = 10.dp))
                }
            }
            EsfocarSprite(mood = mood, alto = 150.dp)
        }
    }
}

@Composable
private fun Spacer8() = Box(Modifier.height(4.dp))

@Composable
private fun SyncCard(
    estado: SyncUiState,
    onSincronizar: () -> Unit,
    modifier: Modifier = Modifier
) {
    TarjetaEsfocar(modifier = modifier.fillMaxWidth()) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Contenido nuevo",
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                text = estado.mensaje
                    ?: "Descarga contenido nuevo cuando tengas conexión. Es opcional.",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedButton(
                onClick = onSincronizar,
                enabled = !estado.sincronizando,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (estado.sincronizando) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
                } else {
                    Icon(Icons.Filled.Sync, contentDescription = null, modifier = Modifier.size(18.dp))
                }
                Text(
                    text = if (estado.sincronizando) "Sincronizando…" else "Sincronizar contenido",
                    modifier = Modifier.padding(start = 8.dp)
                )
            }
        }
    }
}

/** Botón grande dorado con lo que más conviene hacer ahora. */
@Composable
private fun AccionPrincipal(titulo: String, detalle: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val haptico = LocalHapticFeedback.current
    Card(
        onClick = {
            haptico.performHapticFeedback(HapticFeedbackType.LongPress)
            onClick()
        },
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent),
        elevation = CardDefaults.cardElevation(defaultElevation = 6.dp, pressedElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .background(Brush.linearGradient(listOf(DoradoClaro, DoradoEscudo)))
                .padding(horizontal = 18.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(titulo, style = MaterialTheme.typography.titleLarge, color = TextoSobreDorado)
                Text(detalle, style = MaterialTheme.typography.bodyMedium, color = TextoSobreDorado.copy(alpha = 0.85f))
            }
            Box(
                modifier = Modifier
                    .padding(start = 12.dp)
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(VerdeCarabinerosOscuro),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = DoradoClaro, modifier = Modifier.size(30.dp))
            }
        }
    }
}

/** Aviso destacado (algo pendiente) con borde dorado. */
@Composable
private fun AvisoCard(titulo: String, detalle: String, icono: ImageVector, onClick: () -> Unit, modifier: Modifier = Modifier) {
    TarjetaEsfocar(
        modifier = modifier.fillMaxWidth(),
        onClick = onClick,
        borde = BorderStroke(1.5.dp, MaterialTheme.colorScheme.secondary)
    ) {
        Row(modifier = Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            Insignia(icono = icono, tamano = 40.dp)
            Column(modifier = Modifier.weight(1f).padding(horizontal = 14.dp)) {
                Text(titulo, style = MaterialTheme.typography.titleMedium)
                Text(
                    detalle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.secondary
            )
        }
    }
}

/** Acceso en cuadrícula: insignia arriba, título y una línea de contexto. */
@Composable
private fun AccesoTile(titulo: String, detalle: String, icono: ImageVector, onClick: () -> Unit, modifier: Modifier = Modifier) {
    TarjetaEsfocar(modifier = modifier, onClick = onClick) {
        Column(
            modifier = Modifier.padding(16.dp).fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Insignia(icono = icono, tamano = 46.dp)
            Column {
                Text(titulo, style = MaterialTheme.typography.titleMedium)
                Text(
                    detalle,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f)
                )
            }
        }
    }
}
