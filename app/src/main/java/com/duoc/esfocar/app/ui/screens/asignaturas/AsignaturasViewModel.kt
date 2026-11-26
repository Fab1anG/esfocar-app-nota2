package com.duoc.esfocar.app.ui.screens.asignaturas

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.esfocar.app.data.repository.AsignaturaConUnidades
import com.duoc.esfocar.app.data.repository.CatalogoRepository
import com.duoc.esfocar.app.data.repository.ProgresoAsignatura
import com.duoc.esfocar.app.data.repository.ResultadoRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

data class AsignaturaUi(
    val contenido: AsignaturaConUnidades,
    val progreso: ProgresoAsignatura?
)

class AsignaturasViewModel(
    catalogo: CatalogoRepository,
    resultados: ResultadoRepository
) : ViewModel() {

    val asignaturas: StateFlow<List<AsignaturaUi>> = combine(
        catalogo.observarAsignaturas(),
        resultados.observarProgreso()
    ) { catalogoLista, progresoLista ->
        catalogoLista.map { c ->
            AsignaturaUi(c, progresoLista.firstOrNull { it.asignatura.id == c.asignatura.id })
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())
}
