package com.duoc.esfocar.app.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.duoc.esfocar.app.ui.theme.DoradoClaro
import com.duoc.esfocar.app.ui.theme.Espaciado
import com.duoc.esfocar.app.ui.theme.Formas
import com.duoc.esfocar.app.ui.theme.DoradoEscudo
import com.duoc.esfocar.app.ui.theme.VerdeCarabineros
import com.duoc.esfocar.app.ui.theme.VerdeCarabinerosOscuro
import com.duoc.esfocar.app.ui.theme.VerdeMedio
import com.duoc.esfocar.app.ui.theme.esOscuro
import kotlinx.coroutines.delay

/** Cabecera institucional: degradado verde con filete dorado. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EsfocarTopAppBar(
    title: String,
    subtitle: String? = null,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {}
) {
    Column {
        Box(
            modifier = Modifier.background(
                Brush.horizontalGradient(listOf(VerdeCarabinerosOscuro, VerdeCarabineros, VerdeMedio.copy(alpha = 0.9f)))
            )
        ) {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = title,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (subtitle != null) {
                            Text(
                                text = subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.8f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                },
                navigationIcon = {
                    if (onBack != null) {
                        IconButton(onClick = onBack) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                                contentDescription = "Volver"
                            )
                        }
                    }
                },
                actions = actions,
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White,
                    actionIconContentColor = Color.White
                )
            )
        }
        // Filete dorado bajo la barra: detalle institucional sobrio.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .background(Brush.horizontalGradient(listOf(DoradoEscudo, DoradoClaro, DoradoEscudo)))
        )
    }
}

/**
 * Insignia de ícono: cuadro verde con el ícono en dorado. En modo oscuro el verde sube de tono
 * para que el ícono dorado se siga viendo (antes quedaba dorado claro sobre verde claro).
 */
@Composable
fun Insignia(
    icono: ImageVector,
    modifier: Modifier = Modifier,
    tamano: Dp = 48.dp,
    activa: Boolean = true,
    forma: androidx.compose.ui.graphics.Shape = Formas.insignia
) {
    val oscuro = MaterialTheme.colorScheme.esOscuro
    val fondo = if (oscuro) Brush.linearGradient(listOf(VerdeMedio, VerdeCarabineros))
    else Brush.linearGradient(listOf(VerdeCarabineros, VerdeCarabinerosOscuro))
    Box(
        modifier = modifier
            .size(tamano)
            .clip(forma)
            .background(fondo),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icono,
            contentDescription = null,
            tint = if (activa) DoradoClaro else DoradoClaro.copy(alpha = 0.75f),
            modifier = Modifier.size(tamano * 0.54f)
        )
    }
}

/** Título de sección con barra dorada, para ordenar visualmente las pantallas largas. */
@Composable
fun TituloSeccion(texto: String, modifier: Modifier = Modifier) {
    Row(modifier = modifier, verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .width(4.dp)
                .height(20.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.secondary)
        )
        Text(
            text = texto,
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground,
            modifier = Modifier.padding(start = 10.dp)
        )
    }
}

/** Tarjeta base de la app: superficie elevada con borde fino, para dar profundidad. */
@Composable
fun TarjetaEsfocar(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    contenedor: Color = MaterialTheme.colorScheme.surfaceContainerLowest,
    borde: BorderStroke? = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.22f)),
    content: @Composable ColumnScope.() -> Unit
) {
    val forma = Formas.tarjeta
    val colores = CardDefaults.cardColors(containerColor = contenedor)
    val elevacion = CardDefaults.cardElevation(defaultElevation = 0.dp, pressedElevation = 0.dp)
    if (onClick != null) {
        Card(onClick = onClick, modifier = modifier, shape = forma, colors = colores, border = borde, elevation = elevacion, content = content)
    } else {
        Card(modifier = modifier, shape = forma, colors = colores, border = borde, elevation = elevacion, content = content)
    }
}

/** Entrada escalonada: el elemento aparece subiendo suavemente, con retraso según su [orden]. */
fun Modifier.aparece(orden: Int = 0): Modifier = composed {
    val progreso = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        delay(orden * 55L)
        progreso.animateTo(1f, tween(380))
    }
    graphicsLayer {
        alpha = progreso.value
        translationY = (1f - progreso.value) * 36f
    }
}

/** Indicador de carga centrado, igual en todas las pantallas. */
@Composable
fun EstadoCargando(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth().padding(vertical = Espaciado.xl), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}

/** Indicador de carga pequeño, para dentro de una tarjeta. */
@Composable
fun CargandoEnLinea(modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator(modifier = Modifier.size(28.dp), strokeWidth = 3.dp)
    }
}

/**
 * Estado vacío o de error coherente: Esfocarito con el mensaje y, si corresponde,
 * una acción principal ([accion]) y/o un botón para salir ([onVolver]).
 */
@Composable
fun EstadoVacio(
    mensaje: String,
    modifier: Modifier = Modifier,
    mood: MascotMood = MascotMood.Pensando,
    accion: String? = null,
    onAccion: (() -> Unit)? = null,
    onVolver: (() -> Unit)? = null
) {
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(Espaciado.m)) {
        AssistantMascot(mood = mood, mensaje = mensaje)
        if (accion != null && onAccion != null) {
            Button(onClick = onAccion, modifier = Modifier.fillMaxWidth()) { Text(accion) }
        }
        if (onVolver != null) {
            OutlinedButton(onClick = onVolver, modifier = Modifier.fillMaxWidth()) { Text("Volver") }
        }
    }
}

@Composable
fun FictitiousDataNotice(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.secondaryContainer
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Filled.Info,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = "Contenido ficticio de práctica, guardado en tu dispositivo (funciona sin conexión).",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
                modifier = Modifier.padding(start = 8.dp)
            )
        }
    }
}
