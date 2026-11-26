# Guía de defensa — dónde está cada cosa y qué hace

Todas las rutas son relativas a `app/src/main/java/com/duoc/esfocar/app/` (salvo que diga `backend/`, `test/` o `res/`).
Úsala como índice: *"si me preguntan por X → archivo → función → cómo lo explico"*.

---

## 0. La idea en 30 segundos
App Android (Kotlin + Jetpack Compose + Material 3) para que estudiantes de ESFOCAR repasen contenido y se autoevalúen (trivia, casos, simulacro). Funciona **sin conexión**: todo vive en una base local (Room). Un **microservicio Spring Boot** entrega contenido nuevo y una **API externa (Wikipedia)** amplía los temas. El progreso del alumno **nunca sale del teléfono**.

Arquitectura (de arriba hacia abajo):
```
Pantalla (Composable)  →  ViewModel (StateFlow)  →  Repositorio  →  Room (SQLite)
                                                         ├─ Retrofit → Backend Spring Boot
                                                         └─ Retrofit → Wikipedia
```
- **Composable**: dibuja la UI a partir del estado y avisa eventos (clics). No tiene lógica de negocio.
- **ViewModel**: guarda el estado de la pantalla y sobrevive a rotaciones.
- **Repositorio**: único que habla con Room o la red. Esconde de dónde vienen los datos.
- **Lógica pura** (`object Constancia`, `Practica`, `Validacion`…): funciones sin Android, por eso son fáciles de probar.

---

## 1. Arranque de la app (qué pasa al abrirla)
| Paso | Archivo → función | Qué hace |
|---|---|---|
| 1 | `EsfocarApplication.onCreate` | Crea el canal de notificaciones, reprograma el recordatorio si estaba activo y lanza una corrutina que llama a `syncRepository.cargarInicialSiVacia` |
| 2 | `SyncRepository.cargarInicialSiVacia` | Si Room está vacía, lee `assets/dataset_ficticio.json` y lo importa con `ContenidoImporter.importar` |
| 3 | `EsfocarApplication.datosListos` (StateFlow) | Pasa a `true` cuando termina la carga |
| 4 | `MainActivity.onCreate` | Aplica tema y tamaño de letra de `Preferencias` y llama a `EsfocarApp()` |
| 5 | `ui/navigation/EsfocarNavHost.kt → EsfocarApp` | Espera `datosListos`; si no vio la bienvenida muestra `BienvenidaScreen`, si no, `EsfocarNavigation` (barra inferior + grafo) |

`EsfocarApplication` también crea (de forma `lazy`) la base de datos y **todos los repositorios**: es el "contenedor" de dependencias. Los ViewModels los reciben con `appViewModel { ... }` (`ui/AppViewModel.kt`).

---

## 2. Base de datos local (Room)
**Archivos:** `data/local/AppDatabase.kt`, `entity/Entities.kt`, `dao/Daos.kt`, `relation/Relaciones.kt`, `ContenidoImporter.kt`. Esquemas en `app/schemas/`.

**Tablas (Entities):**
| Entidad | Contenido |
|---|---|
| `AsignaturaEntity` → `UnidadEntity` → `ContenidoEntity` | Jerarquía del material de estudio (cascada por clave foránea) |
| `PreguntaEntity` → `AlternativaEntity` | Preguntas de trivia con alternativas, una correcta y retroalimentación |
| `CasoEntity` → `AlternativaCasoEntity` | Casos prácticos; la alternativa "recomendada" es la correcta |
| `ResultadoEntity` | Cada respuesta del alumno: `tipo` (trivia/caso), `referenciaId`, `esCorrecta`, `fecha` |
| `AnotacionEntity` | Favorito + nota propia por contenido (sin clave foránea a propósito: la sincronización reemplaza contenido y la cascada borraría las notas) |
| `SimulacroEntity` | Historial de simulacros |
| `ReporteEntity` | Reportes de error en preguntas |

**Versión 3.** Migraciones en `AppDatabase.companion`: `MIGRACION_1_2` (agrega anotación y simulacro) y `MIGRACION_2_3` (agrega `fuente` a contenido y la tabla reporte). *Idea clave:* las migraciones **no tocan `resultado`**, así el progreso se conserva. Está probado en `androidTest/.../MigracionRoomTest.kt`.

**DAOs** (`Daos.kt`): interfaces con `@Query`. Las que devuelven `Flow` se actualizan solas cuando cambia la tabla (la UI se redibuja sin pedirlo). Las `suspend` se ejecutan fuera del hilo principal.

**`ContenidoImporter.importar(json)`**: lee el JSON (asignaturas → unidades → contenidos/preguntas/casos), arma las entidades con **ids explícitos** y las inserta en **una transacción** (`db.withTransaction`) con *upsert*. Devuelve la versión del JSON. Es el mismo código para la carga inicial y la sincronización.

---

## 3. Backend (microservicio Spring Boot) — `backend/`
| Archivo | Rol |
|---|---|
| `EsfocarBackendApplication.kt` | `main` de Spring Boot |
| `ContenidoController.kt` | `GET /api/v1/version` y `GET /api/v1/contenido` (`@RestController`) |
| `ContenidoService.kt` | Al iniciar lee `resources/contenido.json` una sola vez; `version()` y `contenido()` |
| `Dtos.kt` | Clases de datos que se serializan a JSON (`DatasetDto`, `VersionDto`…) |
| `test/ContenidoServiceTest.kt` | Prueba el servicio (incluye que su JSON sea idéntico al de la app) |

Puerto 8081 (`application.properties`). Solo lectura: **nunca recibe datos del alumno**.
Levantar: `cd backend && ./gradlew bootRun`.

### Cómo se conecta la app (sincronización)
1. `ui/screens/home/HomeScreen.kt` → botón "Sincronizar contenido" llama `HomeViewModel.sincronizar()`.
2. `HomeViewModel` llama `SyncRepository.sincronizar()` y traduce el resultado a un mensaje (`SyncUiState`).
3. `data/repository/SyncRepository.kt → sincronizar()`:
   - `api.version()` (Retrofit, `data/remote/ContenidoApi.kt`) → lee `{"version": N}`.
   - Si `N <= versionLocal` → `YaActualizado`.
   - Si no → `api.contenido()` → `ContenidoImporter.importar` → guarda la versión en `SharedPreferences("sync")` → `Actualizado(N)`.
   - Cualquier excepción → `Error` (la app **no se bloquea**; `CancellationException` se relanza).
4. La URL por defecto es `BASE_URL` = `http://10.0.2.2:8081/` (`app/build.gradle.kts`; `10.0.2.2` = el `localhost` del PC visto desde el emulador). Se puede cambiar en *Ajustes → Servidor de contenido* (`Preferencias.urlServidor`, validada con `Validacion.urlServidor`). `SyncRepository` recibe un *proveedor* de API (`() -> ContenidoApi`) para construirla con la URL vigente en cada sincronización.
   - **Red en release:** `res/xml/network_security_config.xml` solo permite HTTP plano a `10.0.2.2`, `localhost` y `127.0.0.1`. Antes del cambio, el APK release **no podía sincronizar** (bloqueaba HTTP plano).
5. Retrofit se construye en `EsfocarApplication` (`api`, `lazy`).

---

## 4. API externa (Wikipedia) — "Saber más"
| Archivo | Rol |
|---|---|
| `data/remote/WikipediaApi.kt` | Interfaz Retrofit: `buscar(q, limit)` y `resumen(titulo)` |
| `data/repository/ReferenciaRepository.kt` | `WikipediaParser` (lee el JSON) y `ReferenciaRepository.buscar` (orquesta las 2 llamadas) |
| `ui/screens/contenido/SaberMas.kt` | `SaberMasViewModel` + `SaberMasCard` (la tarjeta en cada unidad) |
| `EsfocarApplication` (`wikipediaApi`) | Cliente OkHttp con `User-Agent` propio (lo exige Wikimedia) y timeouts de 8 s |

Flujo: el alumno escribe un tema (validado: 3–60 caracteres) → `buscar` pide `/w/rest.php/v1/search/title` → toma la `key` del primer resultado → pide `/api/rest_v1/page/summary/{key}` → muestra título, extracto y botón "Abrir el artículo" (`Intent.ACTION_VIEW`).
Estados (`SaberMasUi`): `Inicial`, `Cargando`, `Listo`, `SinResultados`, `SinConexion`. Si la página es de desambiguación o sin texto → "sin resultados". Si no hay red → aviso, y el resto de la app sigue.
Pruebas: `test/.../ReferenciaTest.kt` (API falsa, sin internet).

---

## 5. Pantallas y navegación

### Navegación (`ui/navigation/`)
| Archivo | Rol |
|---|---|
| `Screen.kt` | `sealed class Screen`: rutas (`Home`, `Asignaturas`, `Practicar`, `Progreso`, `Contenido`, `Trivia`, `Caso`, `Simulacro`, `Asistente`, `Buscar`, `Favoritos`, `Ajustes`). Cada una con su `create(...)` que arma la ruta con argumentos (ej. `"contenido/$unidadId"`) |
| `EsfocarNavHost.kt` | `EsfocarApp` (bienvenida o navegación), `EsfocarNavigation` (Scaffold con barra inferior, burbuja de Esfocarito, celebración de nivel) |
| `GrafoNavegacion.kt` | `EsfocarNavHost`: el `NavHost` con todas las rutas, argumentos tipados y animaciones (fundido entre pestañas, deslizamiento hacia un detalle) |
| `BarraInferior.kt` | Las 4 pestañas y `navigateToTab` (usa `popUpTo(Home){saveState}`, `launchSingleTop`, `restoreState` para conservar el estado de cada pestaña) |

### Qué hace cada pantalla (`ui/screens/<nombre>/`)
| Pantalla | Archivos | Función |
|---|---|---|
| Bienvenida | `BienvenidaScreen` | Pager de 3 páginas; la última pide el nombre (validado) |
| Inicio | `HomeScreen`, `HomeViewModel` | Saludo, avance general, racha/grado/meta, "Continuar estudiando", accesos, sincronizar |
| Asignaturas | `AsignaturasScreen`, `AsignaturasViewModel` | Lista desplegable con anillo de progreso y nota por asignatura; entra a una unidad |
| Contenido (unidad) | `ContenidoScreen`, `ContenidoViewModel` | Tarjetas de contenido con favorito/nota, botón de trivia, casos y "Saber más" |
| Practicar | `PracticarScreen`, `PracticarViewModel` | Modos: aleatoria, falladas, repaso del día, filtro por dificultad, simulacro |
| Trivia | `TriviaScreen`, `TriviaViewModel` | Responde preguntas con retroalimentación, nota final, reportar error |
| Caso | `CasoScreen`, `CasoViewModel` | Situación simulada → elegir actuación → retroalimentación |
| Simulacro | `SimulacroScreen`, `SimulacroViewModel` | Cronometrado (1,5 min/pregunta, máx. 30), sin retroalimentación, nota por asignatura |
| Progreso | `ProgresoScreen`, `ProgresoViewModel` | Constancia, notas, gráfico de evolución, temas débiles/fuertes, historial, exportar PNG/PDF |
| Asistente | `AsistenteScreen`, `AsistenteViewModel`, `AsistenteEngine` | Chat de Esfocarito 100 % offline |
| Buscar | `BuscarScreen`, `BuscarViewModel` | Búsqueda en contenidos, preguntas y casos |
| Favoritos | `FavoritosScreen`, `FavoritosViewModel` | Contenidos guardados y notas |
| Ajustes | `AjustesScreen` | Nombre, tema, tamaño de letra, meta, recordatorio, respaldo, reiniciar, reportes |

### Componentes reutilizables (`ui/components/`)
`CommonUi.kt` (barra superior verde con filete dorado, `TarjetaEsfocar`, `Insignia`, `EstadoVacio`, `EstadoCargando`, `aparece()` animación escalonada), `AssistantMascot.kt` (sprites y poses de Esfocarito: `MascotMood`), `DraggableMascot.kt` (burbuja arrastrable que se atenúa al hacer scroll), `NivelUi.kt` (insignia del grado y diálogo de ascenso), `ConstanciaUi.kt` (tarjeta de racha y logros), `TarjetaContenido.kt` (contenido + favorito + nota).

### Tema (`ui/theme/`)
`Color.kt` (verde Carabineros `#0B4228`, dorado `#C9971F`), `Theme.kt` (`EsfocarTheme`: Material 3 claro/oscuro; `aciertoColor()`/`errorColor()` cambian de tono en oscuro por contraste AA), `Type.kt` (tipografías), `Dimens.kt` (`Espaciado` y `Formas`).

---

## 6. Gestión de estado (cómo explicarlo)
Patrón repetido en todos los ViewModels:
```kotlin
private val _estado = MutableStateFlow(UiState())   // privado, mutable
val estado: StateFlow<UiState> = _estado             // público, solo lectura
// en la pantalla:
val estado by viewModel.estado.collectAsState()      // la UI se redibuja al cambiar
```
- El estado es una `data class` **inmutable**; para cambiarlo se hace `copy(...)` (`_estado.update { it.copy(...) }`).
- Ejemplo completo: `TriviaViewModel` + `TriviaUiState` (`indice`, `seleccionada`, `aciertos`, `terminado`). Sus transiciones `conRespuesta()` y `avanzar()` son funciones puras y están probadas (`TriviaEstadoTest`).
- Estado efímero de un campo (texto que se escribe): `remember { mutableStateOf }` / `rememberSaveable` (sobrevive a rotación).
- Datos de Room llegan como `Flow` → `combine`/`map` en el repositorio → `StateFlow` en el ViewModel.

---

## 7. Lógica de negocio importante (las preguntas "¿cómo calculas…?")

### Nota (escala chilena 1,0–7,0) — `data/repository/Modelos.kt`
`notaDe(correctas, total) = (100 + 600 * correctas / total) / 100.0` con **aritmética entera**: se trunca a centésimas y evita errores de punto flotante. `formatearNota` usa `RoundingMode.DOWN` → **4,959 se muestra 4,95** (ESFOCAR pidió no aproximar).

### Progreso por asignatura — `ResultadoRepository.calcularProgreso`
Un ítem cuenta como **respondido** si tiene al menos un resultado y como **correcto** según su respuesta **más reciente** (`maxBy { it.id }`). Progreso = respondidos / total de ítems; nota = `notaDe(correctos, respondidos)`. No se guarda: se calcula desde los resultados.

### Racha, meta y logros — `data/repository/Logros.kt → Constancia.calcular`
- Un día cuenta si hay ≥ 1 respuesta. Racha actual = días consecutivos terminando hoy (o ayer: sigue viva).
- `mejorRacha` = racha más larga histórica. `rachaEnRiesgo` = hay racha pero hoy aún no se responde.
- 11 logros (primera trivia, primer caso, 10 aciertos seguidos, meta diaria, rachas 3/7/14/21/30/60, asignatura completada).
- Meta diaria configurable (5/10/15/20, por defecto 10).

### Grados — `data/repository/Nivel.kt`
7 grados por **mejor racha**: Carabinero (0), Cabo 2° (3), Cabo 1° (7), Sargento 2° (14), Sargento 1° (21), Suboficial (30), Suboficial Mayor (60). Se conserva el más alto alcanzado aunque la racha se rompa.

### Modos de práctica — `data/repository/Practica.kt`
- `seleccionar(...)`: filtra por dificultad y según el `ModoPractica` (Unidad, Aleatoria, Falladas, Espaciado); máximo `PREGUNTAS_POR_SESION = 30`.
- **Falladas**: `idsFalladas` = preguntas cuyo último resultado es incorrecto; se ordenan de la más fallada a la menos (`frecuenciaErrores`).
- **Repaso del día (repetición espaciada)**: `idsParaRepasar` — una pregunta fallada vuelve a los **1, 3 y 7 días** (`INTERVALOS_REPASO_DIAS`); un acierto antes de tiempo no adelanta el plan; un nuevo fallo reinicia el ciclo.

### Simulacro — `data/repository/Simulacro.kt` y `SimulacroViewModel`
`armar` mezcla y toma hasta 30; tiempo = 90 s por pregunta (`SEGUNDOS_POR_PREGUNTA`, 30 preguntas = 45 min). El cronómetro es una corrutina (`arrancarCronometro`) cancelada en `onCleared`. Al terminar (manual o por tiempo) `resumir` calcula nota global y por asignatura; las **sin responder cuentan como incorrectas**; se guarda en `SimulacroEntity`.

### Estadísticas — `data/repository/Estadisticas.kt`
`evolucion` (nota por día), `rendimientoPorUnidad`, `masDebiles`/`masFuertes` (umbral 60 %).

### Asistente — `ui/screens/asistente/AsistenteEngine.kt`
Sin IA externa. `responder(entrada, ctx)`: `normalizar` (minúsculas, sin tildes) → `corregir` (tolera errores de tipeo con distancia de edición y sinónimos) → `when` por intenciones (saludo, ayuda, "pregúntame", progreso, falladas, offline, examen, decimales, caso) → `buscarContenido` en el material real de Room → si no sabe, `noEntendi` (**no inventa**, dice de qué sí puede hablar). `AsistenteViewModel` maneja los mensajes (`MensajeChat`: `Usuario`, `Asistente`, `Quiz`) y la pregunta de práctica dentro del chat (guarda el resultado).

### Búsqueda — `data/repository/Buscador.kt`
`normalizar` (sin tildes/mayúsculas), `buscar` filtra, `extracto` recorta el texto alrededor de la coincidencia. Mínimo 2 letras (`Buscador.MINIMO_CARACTERES`).

---

## 8. Formularios validados — `ui/Validacion.kt`
Funciones puras `String -> String?` (mensaje de error o `null` si es válido).
| Función | Regla | Dónde se usa |
|---|---|---|
| `nombre` | Opcional; 2–30, solo letras/espacios/guion/apóstrofo (regex `^[\p{L}][\p{L} '\-]*$`) | `BienvenidaScreen`, `AjustesScreen` |
| `nota` | Máx. 500 | `TarjetaContenido` (diálogo de nota) |
| `comentarioReporte` | Opcional (mín. 5 si se escribe); obligatorio con motivo "Otro" | `TriviaScreen` (`DialogoReporte`) |
| `busqueda` | 3–60 | `SaberMas.kt` |
| `urlServidor` / `normalizarUrl` | `http(s)://host[:puerto]`, puerto 1–65535; agrega `/` final (Retrofit lo exige) | `AjustesScreen` (sección "Servidor de contenido") |

En pantalla: `OutlinedTextField(isError = error != null, supportingText = { Text(error ?: "n/30") })` y el botón de guardar con `enabled = error == null`. Pruebas: `test/.../ValidacionTest.kt`.

---

## 9. Almacenamiento y datos del usuario
- **Preferencias** (`data/repository/Preferencias.kt`, `SharedPreferences("ajustes")`): nombre, tema (`TemaApp`), tamaño de letra (`TamanoLetra`), meta diaria, recordatorio, bienvenida vista, nivel celebrado. Expone `StateFlow` para que la UI reaccione.
- **Respaldo** (`Respaldo.kt`, `RespaldoRepository`): `aJson`/`desdeJson` exportan e importan progreso, simulacros, favoritos y notas; **valida antes de importar** (`RespaldoInvalidoException`) y el archivo nunca se envía al servidor. `reiniciar()` borra el progreso (con confirmación).
- **Reportes de error** (`ReporteRepository`): se guardan solo en el teléfono; `Reportes.aTexto` los exporta para compartir.
- **Compartir progreso** (`exportar/ExportadorProgreso.kt`): dibuja una imagen (`Canvas`) o un PDF (`PdfDocument`) y lo comparte con `FileProvider` (`res/xml/file_paths.xml`).

## 10. Notificaciones y widget
- **Recordatorio diario** (`notificaciones/Recordatorios.kt`): `programar` agenda una alarma inexacta (`setAndAllowWhileIdle`, sin permisos especiales); `proximaEjecucion` calcula hoy/mañana; `RecordatorioReceiver` muestra la notificación y reprograma; `ArranqueReceiver` reagenda tras reiniciar el teléfono. Pide `POST_NOTIFICATIONS` solo al activarlo.
- **Widget** (`widget/ProgresoWidget.kt`, `res/layout/widget_progreso.xml`, `res/xml/widget_progreso_info.xml`): `RemoteViews` con racha, grado, meta y repaso. `TextosWidget.de` arma los textos (probado). Se refresca en `MainActivity.onStop` y cada 30 min.

---

## 11. Pruebas
| Dónde | Qué prueban |
|---|---|
| `test/.../repository/ConstanciaTest`, `NivelTest` | Racha, logros, grados |
| `NuevasFuncionesTest`, `RespaldoYMetaTest` | Repaso espaciado, simulacro, estadísticas, respaldo, meta |
| `ui/screens/trivia/TriviaEstadoTest` | Transiciones de estado de la trivia |
| `ui/screens/asistente/AsistenteEngineTest` | Intenciones, tolerancia a errores, no inventar |
| `ui/ValidacionTest` | Todas las reglas de validación |
| `data/repository/ReferenciaTest` | Parser y repositorio de Wikipedia con API falsa |
| `widget/TextosWidgetTest` | Textos del widget |
| `backend/src/test/` | Servicio de contenido y arranque de Spring |
| `androidTest/.../MigracionRoomTest` | Migración 2→3 conserva los datos |
| `androidTest/.../ComponentesUiTest` | Componentes Compose (estado vacío, barra superior, tarjeta) |

Ejecutar: `./gradlew :app:testDebugUnitTest` · `cd backend && ./gradlew test` · `./gradlew connectedDebugAndroidTest` (emulador).

---

## 12. Flujos de punta a punta (para explicar "qué pasa cuando…")

**Respondo una pregunta de trivia**
`TriviaScreen` (clic en alternativa) → `TriviaViewModel.responder(i)` → `TriviaUiState.conRespuesta(i)` actualiza `seleccionada` y `aciertos` → `ResultadoRepository.registrar(tipo, id, esCorrecta)` inserta un `ResultadoEntity` en Room → los `Flow` de progreso, racha y estadísticas se re-emiten solos → Inicio y Progreso se actualizan sin recargar.

**Cierro y reabro la app**
Room persiste los resultados; `Preferencias` persiste ajustes; la racha/progreso se **recalculan** desde `resultado`.

**Sin internet**
Todo sale de Room. `sincronizar` y `SaberMas` devuelven `Error` → solo un mensaje.

**Cambio el tema**
`AjustesScreen` → `Preferencias.elegirTema` → `StateFlow` → `MainActivity` lo observa → `EsfocarTheme(darkTheme = …)` recompone toda la app.

---

## 13. Construcción y APK firmado
`app/build.gradle.kts`: `signingConfigs` lee `keystore.properties` (fuera de git); `buildTypes.release` con `isMinifyEnabled = true` (R8) e `isShrinkResources = true`; `proguard-rules.pro` conserva las interfaces Retrofit (`ContenidoApi`, `WikipediaApi`). `./gradlew :app:assembleRelease` → `app/build/outputs/apk/release/app-release.apk`. Verificar con `apksigner verify`. Detalle en `docs/ENTREGA.md`.

---

## 14. Modificaciones que podrían pedirte (y cómo hacerlas)
| Pedido | Dónde tocar |
|---|---|
| Cambiar la meta diaria por defecto | `META_DIARIA` en `data/repository/Logros.kt` |
| Cambiar días de repaso espaciado | `INTERVALOS_REPASO_DIAS` en `Practica.kt` |
| Cambiar preguntas por sesión / tiempo del simulacro | `PREGUNTAS_POR_SESION` (`Practica.kt`), `SEGUNDOS_POR_PREGUNTA` (`Simulacro.kt`) |
| Cambiar umbrales de grados | `Nivel.kt` (`desdeDias`) |
| Cambiar color institucional | `ui/theme/Color.kt` (y `res/values/colors.xml`) |
| Agregar una regla de validación | `Validacion.kt` + usarla en `isError`/`supportingText` + test en `ValidacionTest` |
| Agregar una pantalla | `Screen.kt` (ruta) + `GrafoNavegacion.kt` (`composable`) + `Pantalla` + `ViewModel` |
| Agregar un endpoint al backend | `ContenidoController.kt` (`@GetMapping`) + método en `ContenidoService` + función en `ContenidoApi.kt` |
| Cambiar la URL del backend | `BASE_URL` en `app/build.gradle.kts` (física: IP del PC en la red local) |
| Cambiar el tema de Wikipedia por defecto | `SaberMasCard(temaInicial = …)` en `ContenidoScreen.kt` |
| Agregar una intención al asistente | Un `tiene(n, "palabra", …) ->` nuevo en `AsistenteEngine.responder` + test |
| Agregar contenido / preguntas | `assets/dataset_ficticio.json` y `backend/src/main/resources/contenido.json` (deben ser idénticos; subir `version`) |
| Agregar una columna a Room | Entity + subir `version` + `Migration` + exportar esquema + `MigracionRoomTest` |

---

## 15. Respuestas cortas a preguntas típicas
- **¿Por qué Room y no solo SharedPreferences?** Son datos relacionales y consultables (asignaturas→unidades→preguntas, miles de resultados); `SharedPreferences` es solo para ajustes simples.
- **¿Por qué `Flow`?** La UI se actualiza sola cuando cambia la tabla; no hay que recargar manualmente.
- **¿Por qué ViewModel?** Conserva el estado ante rotaciones y separa la lógica de la UI.
- **¿Qué es una corrutina / `suspend`?** Código asíncrono que no bloquea el hilo principal; se usa en red, base de datos y cronómetro.
- **¿Cómo evitas que la red rompa la app?** Cada llamada está en `try/catch`; devuelve un tipo `Error` y la UI muestra un aviso.
- **¿Qué datos salen del teléfono?** Ninguno del alumno. El backend solo se lee; Wikipedia recibe únicamente el tema escrito.
- **¿Por qué HTTP plano?** El backend de desarrollo no tiene certificado. Por eso el release solo lo permite hacia el equipo local (`network_security_config.xml`); todo lo demás exige HTTPS (Wikipedia). En producción el backend iría con HTTPS.
- **¿Qué mejorarías?** Backend con HTTPS y autenticación; contenido oficial; pruebas de UI de punta a punta; sprites por grado; probar en teléfono físico y con TalkBack.
