package cl.esfocar.app.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Checklist
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Face
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.Icon
import androidx.compose.material3.ListItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import cl.esfocar.app.ui.AppViewModelProvider
import cl.esfocar.app.ui.components.AssistantBubble
import cl.esfocar.app.ui.components.StaggeredItem
import cl.esfocar.app.ui.documents.DocumentsViewModel

@Composable
fun HomeScreen(
    userName: String?,
    onGoToDocuments: () -> Unit,
    documentsViewModel: DocumentsViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val documentsState by documentsViewModel.state.collectAsStateWithLifecycle()
    val firstName = userName?.trim()?.substringBefore(' ').orEmpty()

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            StaggeredItem(index = 0) {
                Card(
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text(
                            text = if (firstName.isEmpty()) "¡Bienvenido!" else "¡Hola, $firstName!",
                            style = MaterialTheme.typography.headlineMedium
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "Prepara tus exámenes y revisa tu material de estudio en un solo lugar.",
                            style = MaterialTheme.typography.bodyLarge
                        )
                    }
                }
            }

            StaggeredItem(index = 1) {
                ElevatedCard(
                    onClick = onGoToDocuments,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ActionRow(
                        icon = Icons.Default.Description,
                        title = "Mis documentos",
                        subtitle = when (documentsState.documents.size) {
                            0 -> "Aún no has cargado documentos"
                            1 -> "1 documento guardado"
                            else -> "${documentsState.documents.size} documentos guardados"
                        }
                    )
                }
            }

            StaggeredItem(index = 2) {
                ElevatedCard(
                    onClick = onGoToDocuments,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    ActionRow(
                        icon = Icons.Default.UploadFile,
                        title = "Cargar documento",
                        subtitle = "Sube un PDF o Word para estudiar"
                    )
                }
            }

            StaggeredItem(index = 3) {
                Text(
                    text = "Próximamente",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }

            StaggeredItem(index = 4) {
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column {
                        ComingSoonItem(Icons.Default.Quiz, "Trivia de autoevaluación")
                        ComingSoonItem(Icons.Default.Checklist, "Rúbricas de evaluación")
                        ComingSoonItem(Icons.Default.Face, "Asistente conversacional")
                    }
                }
            }

            // Espacio para que la burbuja no tape el último elemento
            Spacer(Modifier.height(80.dp))
        }

        AssistantBubble(
            message = "¡Hola! Pronto podré ayudarte a estudiar y a responder tus dudas.",
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        )
    }
}

@Composable
private fun ActionRow(icon: ImageVector, title: String, subtitle: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(20.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(32.dp)
        )
        Column {
            Text(text = title, style = MaterialTheme.typography.titleMedium)
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun ComingSoonItem(icon: ImageVector, title: String) {
    ListItem(
        headlineContent = { Text(title) },
        leadingContent = { Icon(icon, contentDescription = null) },
        trailingContent = {
            AssistChip(onClick = {}, enabled = false, label = { Text("Pronto") })
        }
    )
}
