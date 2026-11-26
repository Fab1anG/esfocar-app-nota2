package com.duoc.esfocar.app.ui.components

import com.duoc.esfocar.app.ui.Validacion
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.EditNote
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.outlined.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.duoc.esfocar.app.ui.theme.DoradoEscudo

/** Contenido de estudio con estrella de favorito y nota propia (se guardan solo en el dispositivo). */
@Composable
fun TarjetaContenido(
    titulo: String,
    texto: String,
    favorito: Boolean,
    nota: String,
    onFavorito: () -> Unit,
    onGuardarNota: (String) -> Unit,
    modifier: Modifier = Modifier,
    subtitulo: String? = null,
    fuente: String = ""
) {
    var editando by remember { mutableStateOf(false) }

    TarjetaEsfocar(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = titulo, style = MaterialTheme.typography.titleMedium)
                    if (subtitulo != null) {
                        Text(
                            text = subtitulo,
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(onClick = onFavorito) {
                    Icon(
                        imageVector = if (favorito) Icons.Filled.Star else Icons.Outlined.StarBorder,
                        contentDescription = if (favorito) "Quitar de favoritos" else "Guardar en favoritos",
                        tint = if (favorito) DoradoEscudo else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = { editando = true }) {
                    Icon(
                        imageVector = Icons.Filled.EditNote,
                        contentDescription = if (nota.isEmpty()) "Agregar nota" else "Editar nota",
                        tint = if (nota.isEmpty()) MaterialTheme.colorScheme.onSurfaceVariant
                        else MaterialTheme.colorScheme.primary
                    )
                }
            }
            Text(
                text = texto,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (fuente.isNotBlank()) {
                Text(
                    text = "Fuente: $fuente",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            if (nota.isNotEmpty()) {
                Card(
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
                ) {
                    Column(modifier = Modifier.fillMaxWidth().padding(12.dp)) {
                        Text(
                            text = "Mi nota",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                        Text(
                            text = nota,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
            }
        }
    }

    if (editando) {
        DialogoNota(
            tituloContenido = titulo,
            notaInicial = nota,
            onGuardar = {
                onGuardarNota(it)
                editando = false
            },
            onCancelar = { editando = false }
        )
    }
}

@Composable
private fun DialogoNota(
    tituloContenido: String,
    notaInicial: String,
    onGuardar: (String) -> Unit,
    onCancelar: () -> Unit
) {
    var texto by remember { mutableStateOf(notaInicial) }
    val errorNota = Validacion.nota(texto)
    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text("Nota: $tituloContenido", maxLines = 2) },
        text = {
            OutlinedTextField(
                value = texto,
                onValueChange = { texto = it.take(Validacion.NOTA_MAX + 1) },
                label = { Text("Escribe tu nota") },
                minLines = 3,
                isError = errorNota != null,
                supportingText = { Text(errorNota ?: "${texto.length}/${Validacion.NOTA_MAX}") },
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = { TextButton(onClick = { onGuardar(texto) }, enabled = errorNota == null) { Text("Guardar") } },
        dismissButton = { TextButton(onClick = onCancelar) { Text("Cancelar") } }
    )
}
