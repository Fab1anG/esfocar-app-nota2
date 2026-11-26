package com.duoc.esfocar.app.ui.screens.progreso

import com.duoc.esfocar.app.ui.components.TarjetaEsfocar
import com.duoc.esfocar.app.ui.components.TituloSeccion
import com.duoc.esfocar.app.ui.components.aparece
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.Card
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
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.duoc.esfocar.app.data.local.entity.SimulacroEntity
import com.duoc.esfocar.app.data.repository.EstadisticasUi
import com.duoc.esfocar.app.data.repository.PuntoEvolucion
import com.duoc.esfocar.app.data.repository.ProgresoAsignatura
import com.duoc.esfocar.app.data.repository.RendimientoUnidad
import com.duoc.esfocar.app.data.repository.Simulacro
import com.duoc.esfocar.app.data.repository.formatearNota
import com.duoc.esfocar.app.data.repository.notaDe
import com.duoc.esfocar.app.exportar.DatosExporte
import com.duoc.esfocar.app.exportar.ExportadorProgreso
import com.duoc.esfocar.app.ui.appViewModel
import com.duoc.esfocar.app.ui.components.EsfocarTopAppBar
import com.duoc.esfocar.app.ui.components.FilaLogro
import com.duoc.esfocar.app.ui.components.TarjetaConstancia
import com.duoc.esfocar.app.ui.theme.errorColor
import com.duoc.esfocar.app.ui.theme.aciertoColor
import com.duoc.esfocar.app.ui.theme.Acierto
import com.duoc.esfocar.app.ui.theme.DoradoEscudo
import com.duoc.esfocar.app.ui.theme.ErrorRespuesta
import java.time.format.DateTimeFormatter
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun ProgresoScreen(onEstudiarUnidad: (Int) -> Unit = {}) {
    val viewModel = appViewModel {
        ProgresoViewModel(it.resultadoRepository, it.simulacroRepository, it.preferencias)
    }
    val asignaturas by viewModel.progreso.collectAsState()
    val estudio by viewModel.estudio.collectAsState()
    val estadisticas by viewModel.estadisticas.collectAsState()
    val simulacros by viewModel.simulacros.collectAsState()
    val nombre by viewModel.preferencias.nombre.collectAsState()

    val contexto = LocalContext.current
    val scope = rememberCoroutineScope()

    fun exportar(pdf: Boolean) {
        val e = estudio ?: return
        val datos = DatosExporte(nombre, asignaturas, e)
        scope.launch {
            val archivo = withContext(Dispatchers.IO) {
                if (pdf) ExportadorProgreso.crearPdf(contexto, datos) else ExportadorProgreso.crearImagen(contexto, datos)
            }
            ExportadorProgreso.compartir(contexto, archivo, if (pdf) "application/pdf" else "image/png")
        }
    }

    Scaffold(
        topBar = { EsfocarTopAppBar(title = "Progreso", subtitle = "Avance, estadísticas y logros") }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            estudio?.let { TarjetaConstancia(it, modifier = Modifier.aparece(0)) }

            asignaturas.forEachIndexed { i, a -> Box(Modifier.aparece(i + 1)) { TarjetaProgreso(a) } }

            Titulo("Evolución de la nota")
            TarjetaEsfocar(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    val e = estadisticas
                    when {
                        e == null -> CircularProgressIndicator()
                        e.evolucion.isEmpty() -> Text(
                            "Responde ejercicios para ver cómo evoluciona tu nota día a día.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        else -> GraficoEvolucion(e.evolucion)
                    }
                }
            }

            estadisticas?.let { UnidadesDestacadas(it, onEstudiarUnidad) }

            if (simulacros.isNotEmpty()) {
                Titulo("Simulacros recientes")
                TarjetaEsfocar(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        simulacros.take(5).forEach { FilaSimulacro(it) }
                    }
                }
            }

            estudio?.let { e ->
                Titulo("Logros (${e.logros.count { it.desbloqueado }} de ${e.logros.size})")
                TarjetaEsfocar(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        e.logros.forEach { FilaLogro(it) }
                    }
                }
            }

            Titulo("Compartir mi progreso")
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(onClick = { exportar(pdf = false) }, enabled = estudio != null, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Filled.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text("Imagen", modifier = Modifier.padding(start = 8.dp))
                }
                OutlinedButton(onClick = { exportar(pdf = true) }, enabled = estudio != null, modifier = Modifier.weight(1f)) {
                    Icon(Icons.Filled.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text("PDF", modifier = Modifier.padding(start = 8.dp))
                }
            }

            Text(
                text = "Las notas se muestran con dos decimales exactos (sin aproximar), " +
                    "según lo solicitado por ESFOCAR.",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            // Espacio para que la burbuja del asistente no tape la última tarjeta.
            Box(Modifier.size(64.dp))
        }
    }
}

@Composable
private fun Titulo(texto: String) {
    TituloSeccion(texto, modifier = Modifier.padding(top = 8.dp))
}

@Composable
private fun TarjetaProgreso(p: ProgresoAsignatura) {
    val nota = p.nota
    TarjetaEsfocar(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                CircularProgressIndicator(
                    progress = { p.progreso },
                    modifier = Modifier.size(64.dp),
                    strokeWidth = 6.dp,
                    color = MaterialTheme.colorScheme.secondary,
                    trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.15f)
                )
                Text(
                    text = "${(p.progreso * 100).toInt()}%",
                    style = MaterialTheme.typography.labelLarge
                )
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(text = p.asignatura.nombre, style = MaterialTheme.typography.titleMedium)
                Text(
                    text = "${p.respondidos} de ${p.totalItems} ejercicios",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                Text("Nota", style = MaterialTheme.typography.labelLarge)
                Text(
                    text = nota?.let(::formatearNota) ?: "—",
                    style = MaterialTheme.typography.titleLarge,
                    color = when {
                        nota == null -> MaterialTheme.colorScheme.onSurfaceVariant
                        nota >= 4.0 -> aciertoColor()
                        else -> errorColor()
                    }
                )
            }
        }
    }
}

/** Línea de la nota (1.0–7.0) por día de estudio, con la línea de aprobación en 4.0. */
@Composable
private fun GraficoEvolucion(puntos: List<PuntoEvolucion>) {
    val formato = DateTimeFormatter.ofPattern("dd/MM")
    val descripcion = "Evolución de la nota: de ${formatearNota(puntos.first().nota)} el ${puntos.first().dia.format(formato)} " +
        "a ${formatearNota(puntos.last().nota)} el ${puntos.last().dia.format(formato)}, en ${puntos.size} día(s) de estudio."
    val color = MaterialTheme.colorScheme.primary
    val rejilla = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.12f)
    val aprobacion = DoradoEscudo
    val etiqueta = MaterialTheme.colorScheme.onSurfaceVariant

    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        // Eje vertical: 7, 4 y 1 (la nota de aprobación es 4.0).
        Column(modifier = Modifier.height(160.dp), verticalArrangement = Arrangement.SpaceBetween) {
            listOf("7.0", "4.0", "1.0").forEach { Text(it, style = MaterialTheme.typography.labelLarge, color = etiqueta) }
        }
        Canvas(
            modifier = Modifier
                .weight(1f)
                .height(160.dp)
                .semantics { contentDescription = descripcion }
        ) {
            val margen = 8.dp.toPx()
            val alto = size.height - 2 * margen
            val ancho = size.width
            fun y(nota: Double) = margen + alto - ((nota - 1.0) / 6.0).toFloat() * alto
            fun x(i: Int) = if (puntos.size == 1) ancho / 2f else i * ancho / (puntos.size - 1)

            listOf(1.0, 4.0, 7.0).forEach { n ->
                drawLine(
                    color = if (n == 4.0) aprobacion else rejilla,
                    start = Offset(0f, y(n)), end = Offset(ancho, y(n)),
                    strokeWidth = if (n == 4.0) 2.dp.toPx() else 1.dp.toPx()
                )
            }
            val linea = Path()
            puntos.forEachIndexed { i, p ->
                if (i == 0) linea.moveTo(x(i), y(p.nota)) else linea.lineTo(x(i), y(p.nota))
            }
            drawPath(linea, color, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
            puntos.forEachIndexed { i, p -> drawCircle(color, radius = 5.dp.toPx(), center = Offset(x(i), y(p.nota))) }
        }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(puntos.first().dia.format(formato), style = MaterialTheme.typography.labelLarge, color = etiqueta)
            Text("línea dorada = aprobación", style = MaterialTheme.typography.labelLarge, color = etiqueta)
            Text(puntos.last().dia.format(formato), style = MaterialTheme.typography.labelLarge, color = etiqueta)
        }
    }
}

@Composable
private fun UnidadesDestacadas(e: EstadisticasUi, onEstudiar: (Int) -> Unit) {
    if (e.debiles.isEmpty() && e.fuertes.isEmpty()) return
    Titulo("Tus unidades")
    TarjetaEsfocar(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            if (e.debiles.isNotEmpty()) {
                Text("Por reforzar", style = MaterialTheme.typography.titleMedium, color = errorColor())
                Text(
                    "Te conviene releer el contenido y volver a practicar estas unidades.",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                e.debiles.forEach { u ->
                    FilaUnidad(u, errorColor())
                    androidx.compose.material3.TextButton(onClick = { onEstudiar(u.unidadId) }) {
                        Text("Estudiar «${u.unidad}»")
                    }
                }
            }
            if (e.fuertes.isNotEmpty()) {
                Text("Tus fortalezas", style = MaterialTheme.typography.titleMedium, color = aciertoColor())
                e.fuertes.forEach { FilaUnidad(it, aciertoColor()) }
            }
        }
    }
}

@Composable
private fun FilaUnidad(u: RendimientoUnidad, color: Color) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(u.unidad, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.weight(1f))
            Text("${(u.porcentaje * 100).toInt()}% · ${u.correctos}/${u.respondidos}", style = MaterialTheme.typography.labelLarge)
        }
        LinearProgressIndicator(progress = { u.porcentaje }, color = color, modifier = Modifier.fillMaxWidth())
    }
}

@Composable
private fun FilaSimulacro(s: SimulacroEntity) {
    val nota = notaDe(s.correctas, s.total)
    val fecha = java.text.SimpleDateFormat("dd/MM HH:mm", Locale.getDefault()).format(Date(s.fecha))
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f)) {
            Text(fecha, style = MaterialTheme.typography.titleMedium)
            Text(
                "${s.correctas} de ${s.total} correctas · ${Simulacro.formatearTiempo(s.segundos)}",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            text = formatearNota(nota),
            style = MaterialTheme.typography.titleLarge,
            color = if (nota >= 4.0) aciertoColor() else errorColor()
        )
    }
}
