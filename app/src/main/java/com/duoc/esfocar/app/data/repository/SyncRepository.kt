package com.duoc.esfocar.app.data.repository

import android.content.SharedPreferences
import com.duoc.esfocar.app.data.local.AppDatabase
import com.duoc.esfocar.app.data.local.ContenidoImporter
import com.duoc.esfocar.app.data.remote.ContenidoApi
import kotlinx.coroutines.CancellationException
import org.json.JSONObject

sealed interface SyncResultado {
    /** Se descargó contenido nuevo; [version] es la versión ahora instalada. */
    data class Actualizado(val version: Int) : SyncResultado

    data object YaActualizado : SyncResultado

    /** Sin conexión o servidor no disponible: la app sigue funcionando con lo local. */
    data class Error(val motivo: String) : SyncResultado
}

/** Traduce las excepciones de red a un motivo que el alumno pueda entender y reportar. */
object MotivoRed {
    fun describir(e: Throwable): String = when {
        e is java.net.UnknownHostException -> "No hay conexión a internet o la dirección no existe."
        e is java.net.SocketTimeoutException -> "El servidor tardó demasiado en responder."
        e is java.net.ConnectException ->
            "No se pudo conectar con el servidor (¿está encendido y es la dirección correcta?)."
        e.message?.contains("CLEARTEXT", ignoreCase = true) == true ->
            "Android bloquea HTTP sin cifrar hacia esa dirección; usa una URL https://."
        e is retrofit2.HttpException -> "El servidor respondió con error ${e.code()}."
        else -> e.message ?: e.javaClass.simpleName
    }
}

/**
 * Sincroniza contenido nuevo desde el backend (HU-07). Es un extra: cualquier falla
 * se reporta como [SyncResultado.Error] y nunca bloquea el estudio offline.
 * Solo baja contenido; los resultados del alumno jamás se envían.
 */
class SyncRepository(
    private val db: AppDatabase,
    // Proveedor y no instancia: la URL del servidor se puede cambiar en Ajustes, así que la API se
    // construye con la dirección vigente en cada sincronización.
    private val api: () -> ContenidoApi,
    private val prefs: SharedPreferences
) {
    private val importer = ContenidoImporter(db)

    val versionLocal: Int get() = prefs.getInt(CLAVE_VERSION, 0)

    /** Carga inicial desde el dataset empaquetado, solo si la base está vacía. */
    suspend fun cargarInicialSiVacia(leerDataset: () -> String) {
        if (db.asignaturaDao().contar() > 0) return
        val version = importer.importar(leerDataset())
        prefs.edit().putInt(CLAVE_VERSION, version).apply()
    }

    suspend fun sincronizar(): SyncResultado = try {
        // 1) Preguntar al backend qué versión del contenido tiene (llamada GET /api/v1/version).
        val servicio = api()
        val remota = JSONObject(servicio.version().string()).getInt("version")
        // 2) Si la versión del servidor no es más nueva, no hay nada que descargar.
        if (remota <= versionLocal) {
            SyncResultado.YaActualizado
        } else {
            // 3) Hay versión nueva: descargar todo el contenido (GET /api/v1/contenido) y meterlo a Room.
            //    El importador hace upsert, así que los resultados del alumno no se tocan.
            val version = importer.importar(servicio.contenido().string())
            // 4) Recordar la versión instalada para la próxima comparación.
            prefs.edit().putInt(CLAVE_VERSION, version).apply()
            SyncResultado.Actualizado(version)
        }
    } catch (e: CancellationException) {
        throw e // cancelar una corrutina no es un error de red: se deja pasar
    } catch (e: Exception) {
        // Sin internet, servidor caído, JSON mal formado… todo se informa como Error y la app sigue.
        SyncResultado.Error(MotivoRed.describir(e))
    }

    private companion object {
        const val CLAVE_VERSION = "version_contenido"
    }
}
