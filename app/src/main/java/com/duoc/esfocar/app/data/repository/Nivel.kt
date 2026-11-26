package com.duoc.esfocar.app.data.repository

/**
 * Grado de Esfocarito según los días seguidos de estudio. Sigue la escala del personal de
 * nombramiento institucional de Carabineros (Ley 18.961, art. 6), de menor a mayor grado.
 * El nivel conserva el más alto alcanzado (se calcula con la mejor racha): romper la racha
 * no quita el grado.
 */
enum class Nivel(val grado: String, val desdeDias: Int, val lema: String) {
    Carabinero("Carabinero", 0, "Recién comienzas"),
    Cabo2("Cabo 2°", 3, "Ya tomaste el ritmo"),
    Cabo1("Cabo 1°", 7, "Una semana de constancia"),
    Sargento2("Sargento 2°", 14, "Dos semanas sin aflojar"),
    Sargento1("Sargento 1°", 21, "Tres semanas de disciplina"),
    Suboficial("Suboficial", 30, "Un mes de disciplina"),
    SuboficialMayor("Suboficial Mayor", 60, "Dos meses: ejemplo para tu promoción");

    /** Siguiente grado, o null si ya es el más alto. */
    val siguiente: Nivel? get() = entries.getOrNull(ordinal + 1)

    companion object {
        /** El grado más alto cuyo umbral alcanza [dias]. */
        fun paraRacha(dias: Int): Nivel = entries.last { dias >= it.desdeDias }
    }
}
