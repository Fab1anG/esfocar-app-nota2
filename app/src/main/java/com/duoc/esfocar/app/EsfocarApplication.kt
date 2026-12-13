package com.duoc.esfocar.app

import java.util.concurrent.TimeUnit
import okhttp3.OkHttpClient
import com.duoc.esfocar.app.data.repository.CacheReferenciasPrefs
import com.duoc.esfocar.app.data.repository.ReferenciaRepository
import com.duoc.esfocar.app.data.remote.WikipediaApi
import android.app.Application
import androidx.room.Room
import com.duoc.esfocar.app.data.local.AppDatabase
import com.duoc.esfocar.app.data.remote.ContenidoApi
import com.duoc.esfocar.app.data.repository.AnotacionRepository
import com.duoc.esfocar.app.data.repository.BusquedaRepository
import com.duoc.esfocar.app.data.repository.CatalogoRepository
import com.duoc.esfocar.app.data.repository.Preferencias
import com.duoc.esfocar.app.data.repository.ReporteRepository
import com.duoc.esfocar.app.data.repository.RespaldoRepository
import com.duoc.esfocar.app.data.repository.SimulacroRepository
import com.duoc.esfocar.app.notificaciones.Recordatorios
import com.duoc.esfocar.app.data.repository.PracticaRepository
import com.duoc.esfocar.app.data.repository.ResultadoRepository
import com.duoc.esfocar.app.data.repository.SyncRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import retrofit2.Retrofit

/** Instancia Room, la puebla la primera vez con el dataset ficticio y expone los repositorios. */
class EsfocarApplication : Application() {

    // Ámbito de corrutinas de toda la app (hilo de entrada/salida). SupervisorJob: si una tarea
    // falla, no cancela a las demás.
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    // `by lazy`: se crea la primera vez que alguien la usa y después se reutiliza (una sola base).
    // Las migraciones permiten subir de versión sin perder los resultados del alumno.
    val database: AppDatabase by lazy {
        Room.databaseBuilder(this, AppDatabase::class.java, "esfocar.db")
            .addMigrations(AppDatabase.MIGRACION_1_2, AppDatabase.MIGRACION_2_3)
            .build()
    }

    // Repositorios: cada uno recibe la base (o la API) y es lo único que los ViewModels conocen.
    // Aquí está el "contenedor" de dependencias de la app.
    val catalogoRepository: CatalogoRepository by lazy { CatalogoRepository(database) }
    val resultadoRepository: ResultadoRepository by lazy {
        ResultadoRepository(database, preferencias.metaDiaria)
    }
    val practicaRepository: PracticaRepository by lazy { PracticaRepository(database) }

    val anotacionRepository: AnotacionRepository by lazy { AnotacionRepository(database) }
    val busquedaRepository: BusquedaRepository by lazy { BusquedaRepository(database) }
    val simulacroRepository: SimulacroRepository by lazy { SimulacroRepository(database) }
    val respaldoRepository: RespaldoRepository by lazy { RespaldoRepository(database) }
    val reporteRepository: ReporteRepository by lazy { ReporteRepository(database) }
    val preferencias: Preferencias by lazy {
        Preferencias(getSharedPreferences("ajustes", MODE_PRIVATE))
    }

    /** API del backend con la URL que el alumno tenga guardada en Ajustes (por defecto, la del emulador). */
    private fun api(): ContenidoApi {
        // Timeouts cortos: sin servidor o sin internet la sincronización falla rápido en vez de colgarse.
        val cliente = OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(15, TimeUnit.SECONDS)
            .build()
        return Retrofit.Builder().baseUrl(preferencias.urlServidor.value).client(cliente).build()
            .create(ContenidoApi::class.java)
    }

    /** API externa (Wikipedia). Wikimedia exige un User-Agent que identifique a la app. */
    private val wikipediaApi: WikipediaApi by lazy {
        // Cliente HTTP: corta la espera a los 8 s (sin internet no se queda colgado) y agrega
        // un User-Agent a cada petición.
        val cliente = OkHttpClient.Builder()
            .connectTimeout(8, TimeUnit.SECONDS)
            .readTimeout(8, TimeUnit.SECONDS)
            .addInterceptor { cadena ->
                cadena.proceed(
                    cadena.request().newBuilder()
                        .header("User-Agent", "EsfocarApp/${BuildConfig.VERSION_NAME} (proyecto academico Duoc UC DSY1105)")
                        .build()
                )
            }
            .build()
        // Retrofit convierte la interfaz WikipediaApi en llamadas HTTP reales.
        Retrofit.Builder().baseUrl("https://es.wikipedia.org/").client(cliente).build()
            .create(WikipediaApi::class.java)
    }

    // Con caché: los temas ya consultados en "Saber más" se muestran también sin conexión.
    val referenciaRepository: ReferenciaRepository by lazy {
        ReferenciaRepository(wikipediaApi, CacheReferenciasPrefs(getSharedPreferences("referencias", MODE_PRIVATE)))
    }

    val syncRepository: SyncRepository by lazy {
        SyncRepository(database, { api() }, getSharedPreferences("sync", MODE_PRIVATE))
    }

    private val _datosListos = MutableStateFlow(false)

    /** true cuando la base local ya tiene su contenido inicial. */
    val datosListos: StateFlow<Boolean> = _datosListos

    override fun onCreate() {
        super.onCreate()
        // 1) Canal de notificaciones (obligatorio desde Android 8) y 2) reagendar el recordatorio
        // diario si el alumno lo tenía activado.
        Recordatorios.crearCanal(this)
        preferencias.recordatorio.value.let { if (it.activo) Recordatorios.programar(this, it.hora, it.minuto) }
        // 3) En segundo plano: si la base está vacía, cargar el contenido empaquetado en assets.
        // Cuando termina, `datosListos` pasa a true y la UI deja de mostrar la rueda de carga.
        appScope.launch {
            syncRepository.cargarInicialSiVacia {
                assets.open("dataset_ficticio.json").bufferedReader(Charsets.UTF_8).use { it.readText() }
            }
            _datosListos.value = true
        }
    }
}
