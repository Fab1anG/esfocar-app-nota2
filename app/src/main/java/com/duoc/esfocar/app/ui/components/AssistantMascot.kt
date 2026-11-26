package com.duoc.esfocar.app.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ProvidableCompositionLocal
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.painter.BitmapPainter
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.res.imageResource
import androidx.compose.ui.unit.dp
import com.duoc.esfocar.app.R

/**
 * Esfocarito: la mascota/asistente de la app (un carabinero en miniatura con su gorro).
 *
 * - En Trivia y Casos se muestra completa y animada al costado izquierdo, reaccionando
 *   según la respuesta ([AssistantMascot]).
 * - En el resto de la navegación solo aparece la burbuja minimizada ([DraggableMascot]),
 *   que el usuario puede mover y que abre el chat del asistente.
 */
enum class MascotMood(@DrawableRes val sprite: Int, val mensaje: String) {
    Neutral(R.drawable.esfocarito_idle, "¡Vamos! Responde y te acompaño."),
    Saludo(R.drawable.esfocarito_saludo, "¡A sus órdenes! ¿En qué te ayudo?"),
    Acierto(R.drawable.esfocarito_saludo, "¡Muy bien! Respuesta correcta."),
    Error(R.drawable.esfocarito_alerta, "Casi. Revisa la retroalimentación."),
    Animo(R.drawable.esfocarito_arrastrando, "Ánimo, con práctica mejora cada intento."),
    Pensando(R.drawable.esfocarito_pensando, "Déjame pensar…"),
    Sorprendido(R.drawable.esfocarito_sorprendido, "¡Vaya! No me lo esperaba.")
}

/** Abre el chat del asistente; lo provee la navegación y lo usa la burbuja. */
val LocalAbrirAsistente: ProvidableCompositionLocal<() -> Unit> = compositionLocalOf { {} }

/** Pinta el sprite sin suavizado (pixel art nítido al escalar). */
@Composable
private fun spritePainter(@DrawableRes id: Int): Painter {
    val imagen = ImageBitmap.imageResource(id)
    return remember(imagen) { BitmapPainter(imagen, filterQuality = FilterQuality.None) }
}

/** Sprite de Esfocarito con respiración suave y un "salto" al cambiar de estado de ánimo. */
@Composable
fun EsfocarSprite(
    mood: MascotMood,
    alto: androidx.compose.ui.unit.Dp,
    modifier: Modifier = Modifier,
    animado: Boolean = true,
    mostrarGrado: Boolean = false
) {
    val rebote = remember { Animatable(1f) }
    LaunchedEffect(mood) {
        if (animado) {
            rebote.snapTo(0.88f)
            rebote.animateTo(1f, spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
        }
    }
    val respiracion = rememberInfiniteTransition(label = "respiracion")
    val desplazamiento = respiracion.animateFloat(
        initialValue = 0f,
        targetValue = if (animado) -4f else 0f,
        animationSpec = infiniteRepeatable(tween(1100, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "bob"
    )

    Box(modifier = modifier.height(alto)) {
        Image(
            painter = spritePainter(mood.sprite),
            contentDescription = "Esfocarito, el asistente",
            contentScale = ContentScale.Fit,
            modifier = Modifier
                .height(alto)
                .graphicsLayer { translationY = desplazamiento.value * density }
                .scale(rebote.value)
        )
        if (mostrarGrado) {
            InsigniaGrado(
                LocalNivel.current,
                tamano = (alto * 0.22f).coerceAtLeast(22.dp),
                modifier = Modifier.align(Alignment.BottomStart)
            )
        }
    }
}

/** Mascota completa con globo de diálogo (Trivia y Casos). */
@Composable
fun AssistantMascot(
    mood: MascotMood = MascotMood.Neutral,
    modifier: Modifier = Modifier,
    mensaje: String? = null
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        EsfocarSprite(mood = mood, alto = 112.dp, mostrarGrado = true)
        Surface(
            shape = RoundedCornerShape(topStart = 4.dp, topEnd = 18.dp, bottomEnd = 18.dp, bottomStart = 18.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            shadowElevation = 1.dp
        ) {
            Text(
                text = mensaje ?: mood.mensaje,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
            )
        }
    }
}

/** Rostro de Esfocarito en círculo (avatar de los mensajes del asistente). */
@Composable
fun MascotAvatar(
    modifier: Modifier = Modifier,
    mood: MascotMood = MascotMood.Neutral,
    tamano: androidx.compose.ui.unit.Dp = 36.dp,
    borde: androidx.compose.ui.unit.Dp = 1.5.dp
) {
    Box(
        modifier = modifier
            .size(tamano)
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.secondaryContainer)
            .border(borde, MaterialTheme.colorScheme.secondary, CircleShape),
        contentAlignment = Alignment.TopCenter
    ) {
        Image(
            painter = spritePainter(mood.sprite),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.TopCenter,
            modifier = Modifier.size(tamano)
        )
    }
}

/** Esfocarito pequeño con su mensaje: acompaña sin empujar el contenido fuera de la vista. */
@Composable
fun MascotaCompacta(mood: MascotMood, modifier: Modifier = Modifier, mensaje: String = mood.mensaje) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        EsfocarSprite(mood = mood, alto = 72.dp, mostrarGrado = true)
        Surface(
            shape = RoundedCornerShape(topStart = 4.dp, topEnd = 16.dp, bottomEnd = 16.dp, bottomStart = 16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh
        ) {
            Text(
                text = mensaje,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
            )
        }
    }
}
