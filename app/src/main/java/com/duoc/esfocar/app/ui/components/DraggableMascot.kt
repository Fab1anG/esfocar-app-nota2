package com.duoc.esfocar.app.ui.components

import android.content.Context
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private val TAMANO = 64.dp
private val MARGEN = 12.dp

/**
 * Burbuja de Esfocarito que el usuario puede mover donde quiera.
 *
 * - Al agarrarla: se agranda, se sujeta el gorro (pose "arrastrando") y se balancea.
 * - Al soltarla: saluda, rebota y se acomoda en el borde más cercano. Sin textos.
 * - Un toque simple abre el chat. La posición se recuerda entre sesiones.
 *
 * Ocupa todo el espacio disponible pero solo reacciona al toque sobre la burbuja misma.
 */
@Composable
fun DraggableMascot(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    /** Se atenúa mientras la pantalla se desplaza, para no tapar el contenido. */
    atenuada: Boolean = false
) {
    val contexto = LocalContext.current
    val prefs = remember { contexto.getSharedPreferences("ui", Context.MODE_PRIVATE) }
    val densidad = LocalDensity.current
    val scope = rememberCoroutineScope()

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val tamanoPx = with(densidad) { TAMANO.toPx() }
        val margenPx = with(densidad) { MARGEN.toPx() }
        val anchoPx = with(densidad) { maxWidth.toPx() }
        val altoPx = with(densidad) { maxHeight.toPx() }
        val minX = margenPx
        val maxX = (anchoPx - tamanoPx - margenPx).coerceAtLeast(minX)
        val minY = margenPx
        val maxY = (altoPx - tamanoPx - margenPx).coerceAtLeast(minY)

        // Posición guardada como fracción del área, para que sobreviva a cambios de tamaño.
        // La posición es estado síncrono (no Animatable): al soltar hay que leer el valor exacto.
        var posX by remember(maxX) { mutableFloatStateOf(minX + (maxX - minX) * prefs.getFloat(CLAVE_X, 1f)) }
        var posY by remember(maxY) { mutableFloatStateOf(minY + (maxY - minY) * prefs.getFloat(CLAVE_Y, 1f)) }

        var arrastrando by remember { mutableStateOf(false) }
        var mood by remember { mutableStateOf(MascotMood.Neutral) }
        // Cambia en cada suelta para reiniciar el rebote aunque el estado de ánimo se repita.
        var soltadas by remember { mutableStateOf(0) }

        // Rebote al soltar y "salto" al agarrar.
        val escalaObjetivo = if (arrastrando) 1.3f else 1f
        val escala by animateFloatAsState(
            targetValue = escalaObjetivo,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
            label = "escala"
        )
        val rebote = remember { Animatable(1f) }
        LaunchedEffect(soltadas) {
            if (soltadas > 0) {
                rebote.snapTo(0.75f)
                rebote.animateTo(1f, spring(dampingRatio = Spring.DampingRatioHighBouncy, stiffness = Spring.StiffnessLow))
            }
        }

        // Balanceo mientras lo sujetan.
        val balanceo = rememberInfiniteTransition(label = "balanceo")
        val angulo by balanceo.animateFloat(
            initialValue = -9f,
            targetValue = 9f,
            animationSpec = infiniteRepeatable(tween(260), RepeatMode.Reverse),
            label = "angulo"
        )

        // Tras soltarlo vuelve a su pose normal.
        LaunchedEffect(soltadas) {
            if (soltadas > 0) {
                delay(1800)
                mood = MascotMood.Neutral
            }
        }

        val opacidad by animateFloatAsState(if (atenuada && !arrastrando) 0.35f else 1f, tween(250), label = "opacidad")

        Box(
            modifier = Modifier
                .offset { IntOffset(posX.roundToInt(), posY.roundToInt()) }
                .graphicsLayer {
                    rotationZ = if (arrastrando) angulo else 0f
                    alpha = opacidad
                }
                .scale(escala * rebote.value)
                .semantics(mergeDescendants = true) {
                    contentDescription = "Esfocarito, tu asistente"
                    role = Role.Button
                    onClick(label = "Abrir el chat con Esfocarito") {
                        onClick()
                        true
                    }
                }
                .pointerInput(Unit) {
                    detectTapGestures(onTap = { onClick() })
                }
                .pointerInput(maxX, maxY) {
                    detectDragGestures(
                        onDragStart = {
                            arrastrando = true
                            mood = MascotMood.Animo // se sujeta el gorro
                        },
                        onDrag = { cambio, arrastre ->
                            cambio.consume()
                            posX = (posX + arrastre.x).coerceIn(minX, maxX)
                            posY = (posY + arrastre.y).coerceIn(minY, maxY)
                        },
                        onDragEnd = {
                            arrastrando = false
                            mood = MascotMood.Saludo
                            soltadas++
                            val bordeX = if (posX + tamanoPx / 2 < anchoPx / 2) minX else maxX
                            val desdeX = posX
                            scope.launch {
                                animate(
                                    initialValue = desdeX,
                                    targetValue = bordeX,
                                    animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow)
                                ) { valor, _ -> posX = valor }
                            }
                            prefs.edit()
                                .putFloat(CLAVE_X, if (bordeX == minX) 0f else 1f)
                                .putFloat(CLAVE_Y, ((posY - minY) / (maxY - minY).coerceAtLeast(1f)).coerceIn(0f, 1f))
                                .apply()
                        },
                        onDragCancel = {
                            arrastrando = false
                            mood = MascotMood.Neutral
                        }
                    )
                }
        ) {
            MascotAvatar(mood = mood, tamano = TAMANO, borde = 2.dp)
            InsigniaGrado(LocalNivel.current, tamano = 26.dp, modifier = Modifier.align(Alignment.BottomEnd))
        }
    }
}

private const val CLAVE_X = "burbuja_x"
private const val CLAVE_Y = "burbuja_y"
