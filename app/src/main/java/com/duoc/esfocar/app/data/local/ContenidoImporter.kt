package com.duoc.esfocar.app.data.local

import androidx.room.withTransaction
import com.duoc.esfocar.app.data.local.entity.AlternativaCasoEntity
import com.duoc.esfocar.app.data.local.entity.AlternativaEntity
import com.duoc.esfocar.app.data.local.entity.AsignaturaEntity
import com.duoc.esfocar.app.data.local.entity.CasoEntity
import com.duoc.esfocar.app.data.local.entity.ContenidoEntity
import com.duoc.esfocar.app.data.local.entity.PreguntaEntity
import com.duoc.esfocar.app.data.local.entity.UnidadEntity
import org.json.JSONArray
import org.json.JSONObject

/**
 * Importa contenido académico (JSON) a Room. Se usa tanto para la carga inicial
 * (dataset ficticio de `assets`) como para la sincronización con el backend: ambos
 * comparten el mismo formato, con ids explícitos y estables.
 *
 * Es un upsert: el contenido existente se actualiza y el nuevo se agrega. Nunca toca
 * la tabla de resultados, así que el progreso del alumno se conserva.
 */
class ContenidoImporter(private val db: AppDatabase) {

    /** Importa el JSON en una sola transacción y devuelve su versión. */
    suspend fun importar(json: String): Int {
        // 1) Leer el JSON y sacar su número de versión.
        val raiz = JSONObject(json)
        val version = raiz.getInt("version")

        val asignaturas = mutableListOf<AsignaturaEntity>()
        val unidades = mutableListOf<UnidadEntity>()
        val contenidos = mutableListOf<ContenidoEntity>()
        val preguntas = mutableListOf<PreguntaEntity>()
        val alternativas = mutableListOf<AlternativaEntity>()
        val casos = mutableListOf<CasoEntity>()
        val alternativasCaso = mutableListOf<AlternativaCasoEntity>()

        // 2) Recorrer el árbol asignatura -> unidad -> (contenidos, preguntas, casos) y convertir cada
        //    nodo en su entidad de Room. Los ids vienen en el JSON, por eso son estables entre versiones.
        for (a in raiz.getJSONArray("asignaturas").objects()) {
            val asignaturaId = a.getInt("id")
            asignaturas += AsignaturaEntity(asignaturaId, a.getString("nombre"), a.getString("descripcion"))

            for (u in a.getJSONArray("unidades").objects()) {
                val unidadId = u.getInt("id")
                unidades += UnidadEntity(unidadId, asignaturaId, u.getString("nombre"), u.getInt("orden"))

                for (c in u.getJSONArray("contenidos").objects()) {
                    contenidos += ContenidoEntity(
                        c.getInt("id"), unidadId, c.getString("titulo"), c.getString("texto"), c.optString("fuente", "")
                    )
                }
                for (p in u.getJSONArray("preguntas").objects()) {
                    val preguntaId = p.getInt("id")
                    preguntas += PreguntaEntity(preguntaId, unidadId, p.getString("enunciado"), p.getString("dificultad"))
                    for (alt in p.getJSONArray("alternativas").objects()) {
                        alternativas += AlternativaEntity(
                            alt.getInt("id"), preguntaId, alt.getString("texto"),
                            alt.getBoolean("correcta"), alt.getString("retroalimentacion")
                        )
                    }
                }
                for (c in u.getJSONArray("casos").objects()) {
                    val casoId = c.getInt("id")
                    casos += CasoEntity(casoId, unidadId, c.getString("titulo"), c.getString("situacion"))
                    for (alt in c.getJSONArray("alternativas").objects()) {
                        alternativasCaso += AlternativaCasoEntity(
                            alt.getInt("id"), casoId, alt.getString("texto"),
                            alt.getBoolean("recomendada"), alt.getString("retroalimentacion")
                        )
                    }
                }
            }
        }

        // 3) Insertar todo en UNA transacción: o entra completo o no entra nada (nunca queda a medias).
        //    Las inserciones reemplazan por id (upsert): actualiza lo existente y agrega lo nuevo.
        db.withTransaction {
            db.asignaturaDao().insertarTodas(asignaturas)
            db.unidadDao().insertarTodas(unidades)
            db.contenidoDao().insertarTodos(contenidos)
            db.preguntaDao().insertarTodas(preguntas)
            db.alternativaDao().insertarTodas(alternativas)
            db.casoDao().insertarTodos(casos)
            db.alternativaCasoDao().insertarTodas(alternativasCaso)
        }
        return version
    }

    private fun JSONArray.objects(): List<JSONObject> = List(length()) { getJSONObject(it) }
}
