package com.duoc.esfocar.app.data.repository

import com.duoc.esfocar.app.data.local.relation.ItemBuscable
import java.text.Normalizer

/** Buscador sobre todo el contenido; ignora mayúsculas y tildes y exige todas las palabras. */
object Buscador {

    const val MINIMO_CARACTERES = 2
    private const val LARGO_EXTRACTO = 140

    fun normalizar(texto: String): String =
        Normalizer.normalize(texto.lowercase(), Normalizer.Form.NFD)
            .replace(Regex("\\p{InCombiningDiacriticalMarks}+"), "")

    /** Coincidencias en el título valen más que en el texto, para listarlas primero. */
    fun buscar(items: List<ItemBuscable>, consulta: String): List<ItemBuscable> {
        val palabras = normalizar(consulta).split(Regex("\\s+")).filter { it.isNotEmpty() }
        if (palabras.isEmpty() || normalizar(consulta).trim().length < MINIMO_CARACTERES) return emptyList()

        return items
            .mapNotNull { item ->
                val titulo = normalizar(item.titulo)
                val completo = titulo + " " + normalizar(item.texto)
                if (palabras.all { it in completo }) item to palabras.count { it in titulo } else null
            }
            .sortedByDescending { it.second }
            .map { it.first }
    }

    /** Fragmento del texto alrededor de la primera coincidencia, para mostrar en la lista. */
    fun extracto(texto: String, consulta: String): String {
        val limpio = texto.replace(Regex("\\s+"), " ").trim()
        if (limpio.length <= LARGO_EXTRACTO) return limpio
        val primera = normalizar(consulta).split(Regex("\\s+")).firstOrNull { it.isNotEmpty() } ?: ""
        // normalizar() no cambia el largo para texto en español (tildes precompuestas -> 1 carácter).
        val pos = normalizar(limpio).indexOf(primera).coerceAtLeast(0)
        val inicio = (pos - 40).coerceAtLeast(0)
        val fin = (inicio + LARGO_EXTRACTO).coerceAtMost(limpio.length)
        return (if (inicio > 0) "…" else "") + limpio.substring(inicio, fin) + (if (fin < limpio.length) "…" else "")
    }
}
