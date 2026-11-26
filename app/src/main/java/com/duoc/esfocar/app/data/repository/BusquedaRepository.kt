package com.duoc.esfocar.app.data.repository

import com.duoc.esfocar.app.data.local.AppDatabase
import com.duoc.esfocar.app.data.local.relation.ItemBuscable

/** Busca en contenidos, preguntas y casos de toda la base local. */
class BusquedaRepository(private val db: AppDatabase) {
    suspend fun buscar(consulta: String): List<ItemBuscable> =
        Buscador.buscar(db.busquedaDao().todoElTexto(), consulta)
}
