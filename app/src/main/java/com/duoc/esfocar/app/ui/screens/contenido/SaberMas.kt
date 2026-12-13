package com.duoc.esfocar.app.ui.screens.contenido

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.duoc.esfocar.app.data.repository.Referencia
import com.duoc.esfocar.app.data.repository.ReferenciaRepository
import com.duoc.esfocar.app.data.repository.ResultadoReferencia
import com.duoc.esfocar.app.ui.Validacion
import com.duoc.esfocar.app.ui.appViewModel
import com.duoc.esfocar.app.ui.components.CargandoEnLinea
import com.duoc.esfocar.app.ui.components.TarjetaEsfocar
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/** Estado de la consulta a la API externa. */
sealed interface SaberMasUi {
    data object Inicial : SaberMasUi
    data object Cargando : SaberMasUi
    data class Listo(val referencia: Referencia) : SaberMasUi
    data object SinResultados : SaberMasUi
    data object SinConexion : SaberMasUi
}

class SaberMasViewModel(private val repositorio: ReferenciaRepository) : ViewModel() {
    private val _estado = MutableStateFlow<SaberMasUi>(SaberMasUi.Inicial)
    val estado: StateFlow<SaberMasUi> = _estado

    fun buscar(consulta: String) {
        // No hace nada si ya hay una búsqueda en curso o si el texto no pasa la validación.
        // Luego muestra "cargando" y consulta en segundo plano.
        if (_estado.value == SaberMasUi.Cargando || Validacion.busqueda(consulta) != null) return
        _estado.value = SaberMasUi.Cargando
        viewModelScope.launch {
            // Traducir el resultado del repositorio a un estado que la tarjeta sabe dibujar.
            _estado.value = when (val r = repositorio.buscar(consulta)) {
                is ResultadoReferencia.Encontrada -> SaberMasUi.Listo(r.referencia)
                ResultadoReferencia.SinResultados -> SaberMasUi.SinResultados
                is ResultadoReferencia.Error -> SaberMasUi.SinConexion
            }
        }
    }
}

/**
 * "Saber más": consulta la API pública de Wikipedia con el texto que escribe el alumno.
 * Es opcional: sin conexión solo muestra un aviso y el resto de la unidad sigue funcionando.
 */
@Composable
fun SaberMasCard(temaInicial: String, modifier: Modifier = Modifier) {
    val viewModel = appViewModel(key = "saberMas") { SaberMasViewModel(it.referenciaRepository) }
    val estado by viewModel.estado.collectAsState()
    var consulta by rememberSaveable(temaInicial) { mutableStateOf(temaInicial) }
    // Se valida en cada recomposición: `error` es el mensaje bajo el campo, o null si el texto es válido.
    val error = Validacion.busqueda(consulta)
    val contexto = LocalContext.current

    TarjetaEsfocar(modifier = modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text("Saber más (Wikipedia)", style = MaterialTheme.typography.titleMedium)
            Text(
                "Busca un tema en Wikipedia para ampliar lo que estudiaste. Necesita conexión la primera vez; los temas ya consultados se ven sin internet.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            OutlinedTextField(
                value = consulta,
                onValueChange = { consulta = it.take(Validacion.BUSQUEDA_MAX + 1) },
                label = { Text("Tema a buscar") },
                singleLine = true,
                isError = error != null,
                supportingText = { Text(error ?: "${consulta.trim().length}/${Validacion.BUSQUEDA_MAX}") },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { viewModel.buscar(consulta) }),
                modifier = Modifier.fillMaxWidth()
            )
            Button(
                onClick = { viewModel.buscar(consulta) },
                // El botón solo se activa con texto válido y sin otra búsqueda en curso.
                enabled = error == null && estado != SaberMasUi.Cargando,
                modifier = Modifier.fillMaxWidth()
            ) { Text("Buscar en Wikipedia") }

            when (val e = estado) {
                SaberMasUi.Inicial -> Unit
                SaberMasUi.Cargando -> CargandoEnLinea()
                SaberMasUi.SinResultados -> Text("No encontré un artículo para ese tema. Prueba con otras palabras.")
                SaberMasUi.SinConexion ->
                    Text("No se pudo consultar Wikipedia. Revisa tu conexión; puedes seguir estudiando sin ella.")
                is SaberMasUi.Listo -> {
                    Text(e.referencia.titulo, style = MaterialTheme.typography.titleSmall)
                    Text(e.referencia.extracto, style = MaterialTheme.typography.bodyMedium, maxLines = 8)
                    Text(
                        "Fuente: Wikipedia (texto bajo licencia CC BY-SA).",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (e.referencia.url.isNotBlank()) {
                        OutlinedButton(
                            onClick = {
                                contexto.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(e.referencia.url)))
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) { Text("Abrir el artículo") }
                    }
                }
            }
        }
    }
}
