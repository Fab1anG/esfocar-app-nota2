
package cl.esfocar.app.ui.asignaturas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.esfocar.app.data.repository.AsignaturaConUnidades
import cl.esfocar.app.data.repository.CatalogoRepository
import cl.esfocar.app.data.repository.ProgresoAsignatura
import cl.esfocar.app.data.repository.ResultadoRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

class AsignaturasViewModel(
    catalogo: CatalogoRepository,
    resultados: ResultadoRepository
) : ViewModel() {

    val asignaturas: StateFlow<List<AsignaturaConUnidades>> =
        catalogo.observarAsignaturas().stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            emptyList()
        )

    val progreso: StateFlow<List<ProgresoAsignatura>> =
        resultados.observarProgreso().stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5_000),
            emptyList()
        )
}

