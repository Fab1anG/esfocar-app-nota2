package com.duoc.esfocar.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.duoc.esfocar.app.data.repository.Nivel
import com.duoc.esfocar.app.ui.theme.DoradoClaro
import com.duoc.esfocar.app.ui.theme.DoradoEscudo
import com.duoc.esfocar.app.ui.theme.VerdeCarabineros
import com.duoc.esfocar.app.ui.theme.VerdeCarabinerosOscuro
import kotlin.math.cos
import kotlin.math.sin

/** Grado actual de Esfocarito; lo provee la navegación para que burbuja, Trivia y Casos lo muestren. */
val LocalNivel: ProvidableCompositionLocal<Nivel> = compositionLocalOf { Nivel.Carabinero }

/**
 * Insignia del grado dibujada en código: disco verde con borde dorado y, encima,
 * galones (Cabo 2° 1, Cabo 1° 2, Sargento 2° 3, Sargento 1° 4) o estrellas (Carabinero de contorno, Suboficial 1, Suboficial Mayor 3).
 */
@Composable
fun InsigniaGrado(nivel: Nivel, tamano: Dp = 40.dp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(tamano)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(VerdeCarabineros, VerdeCarabinerosOscuro)))
            .border(tamano * 0.06f, Brush.linearGradient(listOf(DoradoClaro, DoradoEscudo)), CircleShape)
            .semantics { contentDescription = "Grado ${nivel.grado}" },
        contentAlignment = Alignment.Center
    ) {
        Canvas(Modifier.size(tamano)) {
            when (nivel) {
                Nivel.Carabinero -> estrella(center, size.minDimension * 0.30f, relleno = false)
                Nivel.Cabo2 -> galones(1)
                Nivel.Cabo1 -> galones(2)
                Nivel.Sargento2 -> galones(3)
                Nivel.Sargento1 -> galones(4)
                Nivel.Suboficial -> estrella(center, size.minDimension * 0.32f)
                Nivel.SuboficialMayor -> {
                    val r = size.minDimension * 0.17f
                    estrella(Offset(center.x, center.y - r * 0.9f), r)
                    estrella(Offset(center.x - r * 1.7f, center.y + r * 0.9f), r)
                    estrella(Offset(center.x + r * 1.7f, center.y + r * 0.9f), r)
                }
            }
        }
    }
}

private fun DrawScope.galones(cantidad: Int) {
    val ancho = size.minDimension * 0.28f
    val alto = size.minDimension * 0.15f
    val separacion = size.minDimension * if (cantidad > 3) 0.14f else 0.17f
    val inicio = center.y - (cantidad - 1) * separacion / 2 - alto / 2
    repeat(cantidad) { i ->
        val y = inicio + i * separacion
        val camino = Path().apply {
            moveTo(center.x - ancho, y)
            lineTo(center.x, y + alto)
            lineTo(center.x + ancho, y)
        }
        drawPath(
            camino, DoradoClaro,
            style = Stroke(width = size.minDimension * 0.085f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
    }
}

private fun DrawScope.estrella(centro: Offset, radio: Float, relleno: Boolean = true) {
    val camino = Path()
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) radio else radio * 0.45f
        val ang = Math.toRadians(-90.0 + i * 36.0)
        val p = Offset(centro.x + (r * cos(ang)).toFloat(), centro.y + (r * sin(ang)).toFloat())
        if (i == 0) camino.moveTo(p.x, p.y) else camino.lineTo(p.x, p.y)
    }
    camino.close()
    if (relleno) drawPath(camino, DoradoClaro)
    else drawPath(camino, DoradoClaro, style = Stroke(width = radio * 0.18f, join = StrokeJoin.Round))
}

/** Celebración al subir de grado: la insignia entra con rebote y se explica qué se logró. */
@Composable
fun DialogoNuevoNivel(nivel: Nivel, onCerrar: () -> Unit) {
    val escala = remember { Animatable(0.2f) }
    LaunchedEffect(nivel) {
        escala.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
    }
    AlertDialog(
        onDismissRequest = onCerrar,
        confirmButton = { TextButton(onClick = onCerrar) { Text("¡A sus órdenes!") } },
        icon = { InsigniaGrado(nivel, tamano = 96.dp, modifier = Modifier.scale(escala.value)) },
        title = { Text("¡Esfocarito ascendió a ${nivel.grado}!", textAlign = TextAlign.Center) },
        text = {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "${nivel.lema}: llevas ${nivel.desdeDias} días seguidos estudiando.",
                    textAlign = TextAlign.Center
                )
                val siguiente = nivel.siguiente
                Text(
                    if (siguiente != null) "El próximo grado es ${siguiente.grado}, a los ${siguiente.desdeDias} días."
                    else "Alcanzaste el grado más alto. ¡Mantén la disciplina!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.75f),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }
        }
    )
}
