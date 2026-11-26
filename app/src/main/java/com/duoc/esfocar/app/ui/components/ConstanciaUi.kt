package com.duoc.esfocar.app.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.duoc.esfocar.app.data.repository.Estudio
import com.duoc.esfocar.app.data.repository.Logro
import com.duoc.esfocar.app.ui.theme.DoradoClaro
import com.duoc.esfocar.app.ui.theme.DoradoEscudo

/** Racha de días y meta diaria; los datos viven solo en el dispositivo. */
@Composable
fun TarjetaConstancia(estudio: Estudio, modifier: Modifier = Modifier) {
    val racha = estudio.rachaActual
    TarjetaEsfocar(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Insignia(icono = Icons.Filled.LocalFireDepartment, activa = racha > 0)
                Column(modifier = Modifier.weight(1f).padding(horizontal = 14.dp)) {
                    Text(
                        text = when (racha) {
                            0 -> "Empieza tu racha hoy"
                            1 -> "1 día de racha"
                            else -> "$racha días seguidos"
                        },
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = when {
                            estudio.rachaEnRiesgo -> "Responde hoy para no perderla"
                            estudio.mejorRacha > racha -> "Tu mejor racha: ${estudio.mejorRacha} días"
                            else -> "Estudia un poco cada día"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                    )
                }
            }
            FilaNivel(estudio)
            val meta = if (estudio.metaCumplida) {
                "¡Meta diaria cumplida! ${estudio.respondidasHoy} ejercicios hoy"
            } else {
                "Meta diaria: ${estudio.respondidasHoy} de ${estudio.metaDiaria} ejercicios"
            }
            Text(text = meta, style = MaterialTheme.typography.labelLarge)
            LinearProgressIndicator(
                progress = { estudio.progresoMeta },
                color = DoradoEscudo,
                trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/** Grado de Esfocarito y cuánto falta de racha para el siguiente. */
@Composable
private fun FilaNivel(estudio: Estudio) {
    val nivel = estudio.nivel
    val faltan = estudio.diasParaSiguienteNivel
    Row(verticalAlignment = Alignment.CenterVertically) {
        InsigniaGrado(nivel, tamano = 36.dp)
        Column(modifier = Modifier.weight(1f).padding(start = 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
                text = if (faltan == null) "Grado: ${nivel.grado} (el más alto)" else "Grado: ${nivel.grado}",
                style = MaterialTheme.typography.labelLarge
            )
            if (faltan != null) {
                Text(
                    text = "${if (faltan == 1) "Falta 1 día" else "Faltan $faltan días"} para ${nivel.siguiente!!.grado}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            }
            LinearProgressIndicator(
                progress = { estudio.progresoNivel },
                color = DoradoEscudo,
                trackColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.12f),
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

/** Fila de un logro: dorado si está desbloqueado, atenuado con candado si no. */
@Composable
fun FilaLogro(logro: Logro, modifier: Modifier = Modifier) {
    val estado = if (logro.desbloqueado) "desbloqueado" else "bloqueado"
    Row(
        modifier = modifier
            .fillMaxWidth()
            .semantics(mergeDescendants = true) {
                contentDescription = "${logro.nombre}, $estado. ${logro.descripcion}"
            },
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (logro.desbloqueado) {
            Insignia(icono = Icons.Filled.EmojiEvents, tamano = 44.dp, forma = CircleShape)
        } else {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.10f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Filled.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        Column(modifier = Modifier.weight(1f).padding(start = 14.dp)) {
            Text(
                text = logro.nombre,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (logro.desbloqueado) 1f else 0.6f)
            )
            Text(
                text = logro.descripcion,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
            )
        }
    }
}
