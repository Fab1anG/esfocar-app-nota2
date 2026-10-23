package cl.esfocar.app.ui.documents

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import cl.esfocar.app.EsfocarApplication
import cl.esfocar.app.data.local.DocumentEntity
import cl.esfocar.app.util.DocKind
import cl.esfocar.app.util.formatDate
import cl.esfocar.app.util.formatSize
import cl.esfocar.app.util.openWithExternalApp
import kotlinx.coroutines.launch
import java.io.File

private sealed interface ViewerState {
    data object Loading : ViewerState
    data object NotFound : ViewerState
    data class Ready(val document: DocumentEntity, val file: File) : ViewerState
}

/** Visualiza un documento: los PDF se muestran dentro de la app y los Word se abren con otra app. */
@Composable
fun DocumentViewerScreen(documentId: Long, snackbarHostState: SnackbarHostState) {
    val context = LocalContext.current
    val container = (context.applicationContext as EsfocarApplication).container
    val scope = rememberCoroutineScope()

    val state by produceState<ViewerState>(ViewerState.Loading, documentId) {
        val userId = container.sessionManager.userId.value
        val document = userId?.let { container.documentRepository.find(documentId, it) }
        val file = document?.let { container.documentRepository.fileOf(it) }
        value = if (document != null && file != null && file.exists()) {
            ViewerState.Ready(document, file)
        } else {
            ViewerState.NotFound
        }
    }

    when (val current = state) {
        ViewerState.Loading -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }

        ViewerState.NotFound -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("No se encontró el documento.", style = MaterialTheme.typography.bodyLarge)
        }

        is ViewerState.Ready -> {
            val document = current.document
            val isPdf = DocKind.fromMime(document.mimeType)?.isPdf == true

            Column(modifier = Modifier.fillMaxSize()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = if (isPdf) Icons.Default.PictureAsPdf else Icons.Default.Description,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = document.nombre,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${formatSize(document.tamano)} · ${formatDate(document.creadoEn)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                Box(modifier = Modifier.weight(1f)) {
                    if (isPdf) {
                        PdfViewer(file = current.file, modifier = Modifier.fillMaxSize())
                    } else {
                        WordPlaceholder()
                    }
                }

                Button(
                    onClick = {
                        val opened = openWithExternalApp(context, current.file, document.mimeType)
                        if (!opened) {
                            scope.launch {
                                snackbarHostState.showSnackbar("No hay una app instalada para abrir este archivo")
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text("Abrir con otra app")
                }
            }
        }
    }
}

@Composable
private fun WordPlaceholder() {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = Icons.Default.Description,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.outline,
            modifier = Modifier.size(72.dp)
        )
        Text(
            text = "Los documentos Word se abren con otra aplicación (Word, Google Docs, WPS…).",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(top = 16.dp)
        )
    }
}

@Composable
private fun PdfViewer(file: File, modifier: Modifier = Modifier) {
    val pdf = remember(file) { runCatching { PdfPages(file) }.getOrNull() }
    DisposableEffect(pdf) {
        onDispose { pdf?.close() }
    }

    if (pdf == null) {
        Box(modifier, contentAlignment = Alignment.Center) {
            Text("No se pudo abrir el PDF (¿está dañado o protegido?).")
        }
        return
    }

    BoxWithConstraints(modifier = modifier) {
        val widthPx = with(LocalDensity.current) { maxWidth.roundToPx() }.coerceIn(1, 1400)
        LazyColumn(
            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            modifier = Modifier.fillMaxSize()
        ) {
            items(count = pdf.pageCount) { index ->
                PdfPageItem(pdf = pdf, index = index, widthPx = widthPx)
            }
        }
    }
}

@Composable
private fun PdfPageItem(pdf: PdfPages, index: Int, widthPx: Int) {
    val bitmap by produceState<android.graphics.Bitmap?>(null, pdf, index, widthPx) {
        value = pdf.render(index, widthPx)
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        val rendered = bitmap
        if (rendered != null) {
            Image(
                bitmap = rendered.asImageBitmap(),
                contentDescription = "Página ${index + 1}",
                contentScale = ContentScale.FillWidth,
                modifier = Modifier.fillMaxWidth()
            )
        } else {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(360.dp),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }
    }
}
