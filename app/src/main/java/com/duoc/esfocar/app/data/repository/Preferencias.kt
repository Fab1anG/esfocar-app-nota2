package com.duoc.esfocar.app.data.repository

import com.duoc.esfocar.app.BuildConfig
import com.duoc.esfocar.app.ui.Validacion
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

enum class TemaApp(val clave: String, val etiqueta: String) {
    Sistema("sistema", "Automático"),
    Claro("claro", "Claro"),
    Oscuro("oscuro", "Oscuro");

    companion object {
        fun desde(clave: String?) = entries.firstOrNull { it.clave == clave } ?: Sistema
    }
}

/** Tamaños de letra disponibles; multiplican el tamaño de texto del sistema. */
enum class TamanoLetra(val clave: String, val etiqueta: String, val escala: Float) {
    Pequena("pequena", "Pequeña", 0.9f),
    Normal("normal", "Normal", 1f),
    Grande("grande", "Grande", 1.15f),
    MuyGrande("muy_grande", "Muy grande", 1.3f);

    companion object {
        fun desde(clave: String?) = entries.firstOrNull { it.clave == clave } ?: Normal
    }
}

/** Metas diarias que el alumno puede elegir (ejercicios por día). */
val METAS_DISPONIBLES = listOf(5, 10, 15, 20)

data class Recordatorio(val activo: Boolean = false, val hora: Int = 19, val minuto: Int = 0)

/** Ajustes del alumno guardados en el dispositivo (nunca se envían al servidor). */
class Preferencias(private val prefs: SharedPreferences) {

    private val _nombre = MutableStateFlow(prefs.getString(NOMBRE, "").orEmpty())
    val nombre: StateFlow<String> = _nombre

    private val _bienvenidaVista = MutableStateFlow(prefs.getBoolean(BIENVENIDA, false))
    val bienvenidaVista: StateFlow<Boolean> = _bienvenidaVista

    private val _tema = MutableStateFlow(TemaApp.desde(prefs.getString(TEMA, null)))
    val tema: StateFlow<TemaApp> = _tema

    private val _tamano = MutableStateFlow(TamanoLetra.desde(prefs.getString(TAMANO, null)))
    val tamano: StateFlow<TamanoLetra> = _tamano

    private val _meta = MutableStateFlow(prefs.getInt(META, META_DIARIA))
    val metaDiaria: StateFlow<Int> = _meta

    private val _recordatorio = MutableStateFlow(
        Recordatorio(
            activo = prefs.getBoolean(REC_ACTIVO, false),
            hora = prefs.getInt(REC_HORA, 19),
            minuto = prefs.getInt(REC_MINUTO, 0)
        )
    )
    val recordatorio: StateFlow<Recordatorio> = _recordatorio

    /** Dirección del backend de contenido. Por defecto la del emulador (10.0.2.2 = el PC). */
    private val _urlServidor = MutableStateFlow(prefs.getString(URL_SERVIDOR, null) ?: URL_POR_DEFECTO)
    val urlServidor: StateFlow<String> = _urlServidor

    /** Guarda la URL ya validada (con "/" final); null restaura la de fábrica. */
    fun guardarUrlServidor(valor: String?) {
        val nueva = valor?.let { Validacion.normalizarUrl(it) } ?: URL_POR_DEFECTO
        prefs.edit().putString(URL_SERVIDOR, nueva).apply()
        _urlServidor.value = nueva
    }

    fun guardarNombre(valor: String) {
        val limpio = valor.trim().take(30)
        prefs.edit().putString(NOMBRE, limpio).apply()
        _nombre.value = limpio
    }

    /** Último grado de Esfocarito cuya subida ya se celebró (ordinal de [Nivel]). */
    private val _nivelCelebrado = MutableStateFlow(prefs.getInt(NIVEL_CELEBRADO, 0))
    val nivelCelebrado: StateFlow<Int> = _nivelCelebrado

    fun marcarNivelCelebrado(nivel: Nivel) {
        prefs.edit().putInt(NIVEL_CELEBRADO, nivel.ordinal).apply()
        _nivelCelebrado.value = nivel.ordinal
    }

    fun marcarBienvenidaVista() {
        prefs.edit().putBoolean(BIENVENIDA, true).apply()
        _bienvenidaVista.value = true
    }

    fun elegirTema(valor: TemaApp) {
        prefs.edit().putString(TEMA, valor.clave).apply()
        _tema.value = valor
    }

    fun elegirTamano(valor: TamanoLetra) {
        prefs.edit().putString(TAMANO, valor.clave).apply()
        _tamano.value = valor
    }

    fun elegirMeta(valor: Int) {
        prefs.edit().putInt(META, valor).apply()
        _meta.value = valor
    }

    fun guardarRecordatorio(valor: Recordatorio) {
        prefs.edit()
            .putBoolean(REC_ACTIVO, valor.activo)
            .putInt(REC_HORA, valor.hora)
            .putInt(REC_MINUTO, valor.minuto)
            .apply()
        _recordatorio.value = valor
    }

    companion object {
        val URL_POR_DEFECTO: String = BuildConfig.BASE_URL
        private const val URL_SERVIDOR = "url_servidor"
        private const val NOMBRE = "nombre"
        private const val NIVEL_CELEBRADO = "nivel_celebrado"
        private const val BIENVENIDA = "bienvenida_vista"
        private const val TEMA = "tema"
        private const val TAMANO = "tamano_letra"
        private const val META = "meta_diaria"
        private const val REC_ACTIVO = "recordatorio_activo"
        private const val REC_HORA = "recordatorio_hora"
        private const val REC_MINUTO = "recordatorio_minuto"
    }
}
