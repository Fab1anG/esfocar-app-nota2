package com.duoc.esfocar.app.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.duoc.esfocar.app.EsfocarApplication
import com.duoc.esfocar.app.MainActivity
import com.duoc.esfocar.app.R
import com.duoc.esfocar.app.data.repository.Estudio
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Textos que muestra el widget; separados para poder probarlos sin Android. */
data class TextosWidget(val racha: String, val grado: String, val meta: String, val repaso: String) {
    companion object {
        fun de(estudio: Estudio, paraRepasar: Int): TextosWidget {
            val dias = estudio.rachaActual
            val racha = when {
                dias <= 0 -> "Empieza tu racha hoy"
                dias == 1 -> "1 día de racha"
                else -> "$dias días de racha"
            }
            val meta = if (estudio.respondidasHoy >= estudio.metaDiaria) "Meta cumplida hoy"
            else "Hoy: ${estudio.respondidasHoy} de ${estudio.metaDiaria} ejercicios"
            val repaso = when {
                estudio.rachaEnRiesgo -> "Tu racha está en riesgo: estudia hoy"
                paraRepasar == 0 -> "Sin repasos pendientes"
                paraRepasar == 1 -> "1 pregunta para repasar"
                else -> "$paraRepasar preguntas para repasar"
            }
            return TextosWidget(racha, "Grado: ${estudio.nivel.grado}", meta, repaso)
        }
    }
}

/**
 * Widget de inicio con la racha, la meta diaria y el repaso del día. Todo se calcula en el
 * dispositivo desde Room; un toque abre la app. Se refresca al salir de la app y cada 30 min.
 */
class ProgresoWidget : AppWidgetProvider() {

    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        val pendiente = goAsync()
        scope.launch {
            try {
                pintar(context, manager, ids)
            } finally {
                pendiente.finish()
            }
        }
    }

    companion object {
        private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

        /** Pide a todos los widgets colocados que se vuelvan a dibujar. */
        fun actualizar(context: Context) {
            val manager = AppWidgetManager.getInstance(context)
            val ids = manager.getAppWidgetIds(ComponentName(context, ProgresoWidget::class.java))
            if (ids.isEmpty()) return
            scope.launch { runCatching { pintar(context, manager, ids) } }
        }

        private suspend fun pintar(context: Context, manager: AppWidgetManager, ids: IntArray) {
            val app = context.applicationContext as EsfocarApplication
            val textos = runCatching {
                val estudio = app.resultadoRepository.observarEstudio().first()
                val repasar = app.practicaRepository.observarCantidadParaRepasar().first()
                TextosWidget.de(estudio, repasar)
            }.getOrNull()

            val abrir = PendingIntent.getActivity(
                context, 0, Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            val vistas = RemoteViews(context.packageName, R.layout.widget_progreso).apply {
                setTextViewText(R.id.widget_racha, textos?.racha ?: "ESFOCAR")
                setTextViewText(R.id.widget_grado, textos?.grado ?: "Repaso y autoevaluación")
                setTextViewText(R.id.widget_meta, textos?.meta ?: "Abre la app para empezar")
                setTextViewText(R.id.widget_repaso, textos?.repaso ?: "")
                setOnClickPendingIntent(R.id.widget_raiz, abrir)
            }
            ids.forEach { manager.updateAppWidget(it, vistas) }
        }
    }
}
