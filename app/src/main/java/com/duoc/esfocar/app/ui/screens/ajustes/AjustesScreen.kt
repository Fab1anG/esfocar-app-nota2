package com.duoc.esfocar.app.ui.screens.ajustes

import com.duoc.esfocar.app.ui.Validacion
import com.duoc.esfocar.app.ui.components.TarjetaEsfocar
import android.Manifest
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.TextButton
import androidx.compose.runtime.rememberCoroutineScope
import com.duoc.esfocar.app.data.repository.METAS_DISPONIBLES
import com.duoc.esfocar.app.data.repository.Respaldo
import com.duoc.esfocar.app.data.repository.RespaldoInvalidoException
import com.duoc.esfocar.app.exportar.ExportadorProgreso
import java.io.File
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.duoc.esfocar.app.EsfocarApplication
import com.duoc.esfocar.app.data.repository.Preferencias
import com.duoc.esfocar.app.data.repository.Recordatorio
import com.duoc.esfocar.app.data.repository.TamanoLetra
import com.duoc.esfocar.app.data.repository.TemaApp
import com.duoc.esfocar.app.notificaciones.Recordatorios
import com.duoc.esfocar.app.ui.components.EsfocarTopAppBar

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AjustesScreen(onBack: () -> Unit) {
    val contexto = LocalContext.current
    val preferencias = (contexto.applicationContext as EsfocarApplication).preferencias

    val nombre by preferencias.nombre.collectAsState()
    val tema by preferencias.tema.collectAsState()
    val tamano by preferencias.tamano.collectAsState()
    val recordatorio by preferencias.recordatorio.collectAsState()
    var nombreEditado by remember(nombre) { mutableStateOf(nombre) }
    val errorNombre = Validacion.nombre(nombreEditado)
    val urlGuardada by preferencias.urlServidor.collectAsState()
    var urlEditada by remember(urlGuardada) { mutableStateOf(urlGuardada) }
    val errorUrl = Validacion.urlServidor(urlEditada)

    val app = contexto.applicationContext as EsfocarApplication
    val scope = rememberCoroutineScope()
    val meta by preferencias.metaDiaria.collectAsState()
    val reportes by app.reporteRepository.observarCantidad().collectAsState(initial = 0)
    var mensaje by remember { mutableStateOf<String?>(null) }
    var pendienteImportar by remember { mutableStateOf<String?>(null) }
    var confirmarReinicio by remember { mutableStateOf(false) }

    // Se valida el archivo antes de pedir confirmación, para no ofrecer importar algo roto.
    val importador = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) scope.launch {
            val texto = withContext(Dispatchers.IO) {
                runCatching { contexto.contentResolver.openInputStream(uri)?.bufferedReader()?.use { it.readText() } }.getOrNull()
            }
            if (texto == null) {
                mensaje = "No se pudo abrir el archivo."
            } else {
                try {
                    Respaldo.desdeJson(texto)
                    pendienteImportar = texto
                } catch (e: RespaldoInvalidoException) {
                    mensaje = e.message
                }
            }
        }
    }

    fun activarRecordatorio(valor: Recordatorio) {
        preferencias.guardarRecordatorio(valor)
        if (valor.activo) Recordatorios.programar(contexto, valor.hora, valor.minuto)
        else Recordatorios.cancelar(contexto)
    }

    val pedirPermiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { }
    // El recordatorio se activa igual aunque se rechace el permiso; solo no se mostraría el aviso.
    fun alternarRecordatorio(activo: Boolean) {
        activarRecordatorio(recordatorio.copy(activo = activo))
        if (activo && Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(contexto, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            pedirPermiso.launch(Manifest.permission.POST_NOTIFICATIONS)
        }
    }

    Scaffold(
        topBar = { EsfocarTopAppBar(title = "Ajustes", subtitle = "Apariencia y recordatorio", onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Grupo("Apariencia")
            Seccion("Tu nombre") {
                OutlinedTextField(
                    value = nombreEditado,
                    onValueChange = { nombreEditado = it.take(Validacion.NOMBRE_MAX + 1) },
                    label = { Text("Nombre para el saludo") },
                    singleLine = true,
                    isError = errorNombre != null,
                    supportingText = { Text(errorNombre ?: "${nombreEditado.trim().length}/${Validacion.NOMBRE_MAX}") },
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedButton(
                    onClick = { preferencias.guardarNombre(nombreEditado) },
                    enabled = errorNombre == null && nombreEditado.trim() != nombre,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Guardar nombre") }
            }

            Seccion("Tema") {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TemaApp.entries.forEach {
                        FilterChip(
                            selected = tema == it,
                            onClick = { preferencias.elegirTema(it) },
                            label = { Text(it.etiqueta) }
                        )
                    }
                }
            }

            Seccion("Tamaño de letra") {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TamanoLetra.entries.forEach {
                        FilterChip(
                            selected = tamano == it,
                            onClick = { preferencias.elegirTamano(it) },
                            label = { Text(it.etiqueta) }
                        )
                    }
                }
                Text(
                    text = "Así se verá el texto de estudio en toda la aplicación.",
                    style = MaterialTheme.typography.bodyLarge
                )
            }

            Grupo("Estudio")
            Seccion("Meta diaria") {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    METAS_DISPONIBLES.forEach {
                        FilterChip(
                            selected = meta == it,
                            onClick = { preferencias.elegirMeta(it) },
                            label = { Text("$it ejercicios") }
                        )
                    }
                }
                Text(
                    text = "Cuántos ejercicios quieres responder cada día para cumplir tu meta.",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Seccion("Recordatorio de estudio") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Avisarme cada día",
                        style = MaterialTheme.typography.bodyLarge,
                        modifier = Modifier.weight(1f)
                    )
                    Switch(
                        checked = recordatorio.activo,
                        onCheckedChange = ::alternarRecordatorio,
                        modifier = Modifier.semantics { contentDescription = "Recordatorio diario de estudio" }
                    )
                }
                OutlinedButton(
                    onClick = {
                        TimePickerDialog(
                            contexto,
                            { _, hora, minuto -> activarRecordatorio(recordatorio.copy(hora = hora, minuto = minuto)) },
                            recordatorio.hora, recordatorio.minuto, true
                        ).show()
                    },
                    enabled = recordatorio.activo,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Hora del aviso: %02d:%02d".format(recordatorio.hora, recordatorio.minuto)) }
                Text(
                    text = "El aviso es una notificación local: no usa internet ni envía tus datos.",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Grupo("Datos")
            Seccion("Servidor de contenido") {
                Text(
                    "Dirección del backend para sincronizar. En el emulador usa http://10.0.2.2:8081; " +
                        "en un teléfono, la URL https:// donde esté publicado el backend (o, por USB, " +
                        "http://localhost:8081 con adb reverse tcp:8081 tcp:8081). La app funciona sin esto.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = urlEditada,
                    onValueChange = { urlEditada = it.take(100) },
                    label = { Text("Dirección del servidor") },
                    singleLine = true,
                    isError = errorUrl != null,
                    supportingText = { Text(errorUrl ?: "Se usa al pulsar «Sincronizar contenido» en Inicio.") },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(
                        onClick = { preferencias.guardarUrlServidor(urlEditada) },
                        enabled = errorUrl == null && Validacion.normalizarUrl(urlEditada) != urlGuardada,
                        modifier = Modifier.weight(1f)
                    ) { Text("Guardar") }
                    OutlinedButton(
                        onClick = { preferencias.guardarUrlServidor(null) },
                        enabled = urlGuardada != Preferencias.URL_POR_DEFECTO,
                        modifier = Modifier.weight(1f)
                    ) { Text("Restaurar") }
                }
            }

            Seccion("Copia de seguridad") {
                Text(
                    text = "Guarda tu progreso, favoritos y notas en un archivo para pasarlos a otro teléfono. " +
                        "El archivo queda en tus manos: la app no lo envía a ningún servidor.",
                    style = MaterialTheme.typography.bodyMedium
                )
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            val json = app.respaldoRepository.exportar()
                            val archivo = withContext(Dispatchers.IO) {
                                File(contexto.cacheDir, "exportes").apply { mkdirs() }
                                    .resolve("respaldo_esfocar.json").also { it.writeText(json) }
                            }
                            ExportadorProgreso.compartir(contexto, archivo, "application/json")
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Exportar respaldo") }
                OutlinedButton(
                    onClick = { importador.launch(arrayOf("application/json", "text/plain", "*/*")) },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Importar respaldo") }
                mensaje?.let {
                    Text(text = it, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                }
            }

            Seccion("Reportes de preguntas") {
                Text(
                    text = if (reportes == 0) "No has reportado ninguna pregunta. Puedes hacerlo desde la trivia, " +
                        "después de responder."
                    else "Tienes $reportes reporte(s) guardado(s) en este teléfono.",
                    style = MaterialTheme.typography.bodyMedium
                )
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            val texto = app.reporteRepository.exportarTexto()
                            val archivo = withContext(Dispatchers.IO) {
                                File(contexto.cacheDir, "exportes").apply { mkdirs() }
                                    .resolve("reportes_esfocar.txt").also { it.writeText(texto) }
                            }
                            ExportadorProgreso.compartir(contexto, archivo, "text/plain")
                        }
                    },
                    enabled = reportes > 0,
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Compartir reportes") }
            }

            Seccion("Reiniciar") {
                Text(
                    text = "Borra tus respuestas, simulacros, racha, favoritos y notas. El contenido de estudio no se toca.",
                    style = MaterialTheme.typography.bodyMedium
                )
                OutlinedButton(
                    onClick = { confirmarReinicio = true },
                    modifier = Modifier.fillMaxWidth()
                ) { Text("Reiniciar mi progreso", color = MaterialTheme.colorScheme.error) }
            }
        }
    }

    pendienteImportar?.let { texto ->
        AlertDialog(
            onDismissRequest = { pendienteImportar = null },
            title = { Text("¿Importar este respaldo?") },
            text = { Text("Reemplazará tu progreso, favoritos y notas actuales por los del archivo.") },
            confirmButton = {
                TextButton(onClick = {
                    pendienteImportar = null
                    scope.launch {
                        mensaje = try {
                            val datos = app.respaldoRepository.importar(texto)
                            "Respaldo importado: ${datos.resultados.size} respuesta(s) y ${datos.simulacros.size} simulacro(s)."
                        } catch (e: RespaldoInvalidoException) {
                            e.message
                        }
                    }
                }) { Text("Importar") }
            },
            dismissButton = { TextButton(onClick = { pendienteImportar = null }) { Text("Cancelar") } }
        )
    }

    if (confirmarReinicio) {
        AlertDialog(
            onDismissRequest = { confirmarReinicio = false },
            title = { Text("¿Reiniciar tu progreso?") },
            text = { Text("Se borrarán tus respuestas, simulacros, favoritos y notas. No se puede deshacer; si quieres conservarlos, exporta antes un respaldo.") },
            confirmButton = {
                TextButton(onClick = {
                    confirmarReinicio = false
                    scope.launch {
                        app.respaldoRepository.reiniciar()
                        mensaje = "Progreso reiniciado."
                    }
                }) { Text("Reiniciar", color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = { TextButton(onClick = { confirmarReinicio = false }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun Grupo(titulo: String) {
    Text(
        text = titulo.uppercase(),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier
            .padding(top = 8.dp, start = 4.dp)
            .semantics { heading() }
    )
}

@Composable
private fun Seccion(titulo: String, contenido: @Composable () -> Unit) {
    TarjetaEsfocar(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(text = titulo, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            contenido()
        }
    }
}
