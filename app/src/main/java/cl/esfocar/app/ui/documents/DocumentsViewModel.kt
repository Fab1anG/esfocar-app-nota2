package cl.esfocar.app.ui.documents

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.esfocar.app.data.SessionManager
import cl.esfocar.app.data.local.DocumentEntity
import cl.esfocar.app.data.repository.DocumentRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class DocumentsUiState(
    val documents: List<DocumentEntity> = emptyList(),
    val isImporting: Boolean = false,
    val searchQuery: String = ""
)

class DocumentsViewModel(
    private val repository: DocumentRepository,
    private val session: SessionManager
) : ViewModel() {

    private val importing = MutableStateFlow(false)
    private val _searchQuery = MutableStateFlow("")

    // Mensajes de una sola vez (snackbar)
    private val _messages = Channel<String>(Channel.BUFFERED)
    val messages: Flow<String> = _messages.receiveAsFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val state: StateFlow<DocumentsUiState> = combine(
        session.userId.flatMapLatest { id ->
            if (id == null) flowOf(emptyList<DocumentEntity>()) else repository.observe(id)
        },
        importing,
        _searchQuery // <-- Combinamos la consulta de búsqueda
    ) { documents, isImporting, query ->

        // Filtramos la lista por el nombre del documento o por el tipo de archivo (p. ej., pdf)
        val filteredList = if (query.isBlank()) {
            documents
        } else {
            documents.filter { doc ->
                doc.nombre.contains(query, ignoreCase = true)
            }
        }

        DocumentsUiState(
            documents = filteredList,
            isImporting = isImporting,
            searchQuery = query
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), DocumentsUiState())

    // Función para actualizar el texto que escribe el usuario en el buscador
    fun onSearchQueryChange(newQuery: String) {
        _searchQuery.value = newQuery
    }
    fun importDocument(uri: Uri) {
        val userId = session.userId.value ?: return
        viewModelScope.launch {
            importing.value = true
            repository.importDocument(userId, uri)
                .onSuccess { _messages.send("«${it.nombre}» cargado correctamente") }
                .onFailure { _messages.send(it.message ?: "No se pudo cargar el documento") }
            importing.value = false
        }
    }

    fun delete(document: DocumentEntity) {
        viewModelScope.launch {
            repository.delete(document)
            _messages.send("Documento eliminado")
        }
    }
}
