package cl.esfocar.app.data.local

import androidx.room.withTransaction
import cl.esfocar.app.data.local.entity.AlternativaCasoEntity
import cl.esfocar.app.data.local.entity.AlternativaEntity
import cl.esfocar.app.data.local.entity.AsignaturaEntity
import cl.esfocar.app.data.local.entity.CasoEntity
import cl.esfocar.app.data.local.entity.ContenidoEntity
import cl.esfocar.app.data.local.entity.PreguntaEntity
import cl.esfocar.app.data.local.entity.UnidadEntity
import org.json.JSONArray
import org.json.JSONObject

class ContenidoImporter(private val db: AppDatabase) {

    suspend fun importar(json: String): Int {
        val raiz = JSONObject(json)
        val version = raiz.getInt("version")

        val asignaturas = mutableListOf<AsignaturaEntity>()
        val unidades = mutableListOf<UnidadEntity>()
        val contenidos = mutableListOf<ContenidoEntity>()
        val preguntas = mutableListOf<PreguntaEntity>()
        val alternativas = mutableListOf<AlternativaEntity>()
        val casos = mutableListOf<CasoEntity>()
        val alternativasCaso = mutableListOf<AlternativaCasoEntity>()

        for (a in raiz.getJSONArray("asignaturas").objects()) {
            val asignaturaId = a.getInt("id")
            asignaturas += AsignaturaEntity(
                asignaturaId,
                a.getString("nombre"),
                a.getString("descripcion")
            )

            for (u in a.getJSONArray("unidades").objects()) {
                val unidadId = u.getInt("id")
                unidades += UnidadEntity(
                    unidadId,
                    asignaturaId,
                    u.getString("nombre"),
                    u.getInt("orden")
                )

                for (c in u.getJSONArray("contenidos").objects()) {
                    contenidos += ContenidoEntity(
                        c.getInt("id"),
                        unidadId,
                        c.getString("titulo"),
                        c.getString("texto"),
                        c.optString("fuente", "")
                    )
                }

                for (p in u.getJSONArray("preguntas").objects()) {
                    val preguntaId = p.getInt("id")
                    preguntas += PreguntaEntity(
                        preguntaId,
                        unidadId,
                        p.getString("enunciado"),
                        p.getString("dificultad")
                    )

                    for (alt in p.getJSONArray("alternativas").objects()) {
                        alternativas += AlternativaEntity(
                            alt.getInt("id"),
                            preguntaId,
                            alt.getString("texto"),
                            alt.getBoolean("correcta"),
                            alt.getString("retroalimentacion")
                        )
                    }
                }

                for (c in u.getJSONArray("casos").objects()) {
                    val casoId = c.getInt("id")
                    casos += CasoEntity(
                        casoId,
                        unidadId,
                        c.getString("titulo"),
                        c.getString("situacion")
                    )

                    for (alt in c.getJSONArray("alternativas").objects()) {
                        alternativasCaso += AlternativaCasoEntity(
                            alt.getInt("id"),
                            casoId,
                            alt.getString("texto"),
                            alt.getBoolean("recomendada"),
                            alt.getString("retroalimentacion")
                        )
                    }
                }
            }
        }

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

    private fun JSONArray.objects(): List<JSONObject> =
        List(length()) { getJSONObject(it) }
}

