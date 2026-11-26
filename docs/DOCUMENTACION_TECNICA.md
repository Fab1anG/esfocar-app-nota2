# Documentación técnica — ESFOCAR

App Android de repaso y autoevaluación para la Escuela de Formación de Carabineros (DSY1105, Duoc UC).
Datos ficticios; offline-first; el progreso del alumno nunca sale del teléfono.

## 1. Cumplimiento de la pauta

| Requisito | Dónde está | Cómo demostrarlo |
|---|---|---|
| Diseño visual con Material 3 | `ui/theme/` (paleta institucional, claro/oscuro), `ui/components/CommonUi.kt`, `ui/theme/Dimens.kt` | Cambiar tema en Ajustes; todas las pantallas usan `MaterialTheme` |
| Formularios validados | `ui/Validacion.kt` (reglas puras) usadas en Bienvenida, Ajustes, notas, reporte de error y "Saber más" | Escribir `Juan123` como nombre: error y botón bloqueado |
| Navegación fluida | `ui/navigation/` (`EsfocarNavHost`, `GrafoNavegacion`, `BarraInferior`, `Screen`) | Barra inferior con 4 pestañas, detalles con transición lateral, `popUpTo` + `saveState` |
| Gestión de estado | `ViewModel` por pantalla + `StateFlow` + `collectAsState` | `AsistenteViewModel`, `TriviaViewModel`, `SaberMasViewModel` |
| Almacenamiento local | Room (`data/local/`, v3 con migraciones) + `SharedPreferences` (`Preferencias`) | Responder una trivia y reiniciar la app: el progreso se conserva |
| Consumo de API externa | `data/remote/WikipediaApi.kt`, `data/repository/ReferenciaRepository.kt`, `ui/screens/contenido/SaberMas.kt` | Abrir una unidad → "Saber más (Wikipedia)" → Buscar (requiere internet) |
| Microservicio Spring Boot propio | `backend/` (`ContenidoController`) + `data/remote/ContenidoApi.kt` + `SyncRepository` | Levantar el backend y pulsar "Sincronizar contenido" en Inicio |
| Pruebas unitarias | `app/src/test/` y `backend/src/test/` | `./gradlew :app:testDebugUnitTest` y `cd backend && ./gradlew test` |
| Pruebas instrumentadas | `app/src/androidTest/` (migración de Room, componentes Compose) | `./gradlew connectedDebugAndroidTest` con emulador |
| APK firmado en release | `app/build.gradle.kts` (`signingConfigs`, `buildTypes.release`, R8) | `./gradlew :app:assembleRelease` y `apksigner verify` |

## 2. Arquitectura

```
UI (Compose, Material 3)  →  ViewModel (StateFlow)  →  Repositorios  →  Room (fuente de verdad)
                                                          ├─ Retrofit → Backend Spring Boot (contenido)
                                                          └─ Retrofit → Wikipedia (API externa)
```

- **MVVM**: cada pantalla tiene su `ViewModel`; se crean con `appViewModel { }` (`ui/AppViewModel.kt`) con acceso a los repositorios de `EsfocarApplication`.
- **Offline-first**: Room manda. Lo remoto es opcional y toda falla de red se convierte en un aviso (`SyncResultado.Error`, `ResultadoReferencia.Error`), nunca bloquea el estudio.
- **Lógica pura y probada**: progreso/notas (`Constancia`, `Estadisticas`), modos de práctica (`Practica`), repaso espaciado, niveles, motor del asistente y validaciones no dependen de Android.

## 3. Servicios remotos

### 3.1 Microservicio propio (Spring Boot + Kotlin, `backend/`)
| Método | Ruta | Respuesta |
|---|---|---|
| GET | `/api/v1/version` | `{"version": 5}` |
| GET | `/api/v1/contenido` | Dataset completo (asignaturas, unidades, contenidos, preguntas, casos) |

Flujo en la app (`SyncRepository.sincronizar`): consulta `/version`; si es mayor que la local, descarga `/contenido` y lo importa a Room con *upsert* (ids estables, los resultados del alumno no se tocan). Solo lectura: nunca recibe datos del alumno.
Ejecutar: `cd backend && ./gradlew bootRun` (puerto 8081).

**Dirección del servidor:** por defecto `http://10.0.2.2:8081/` (el PC visto desde el emulador, `BASE_URL`); se puede cambiar en *Ajustes → Servidor de contenido* (formulario validado, `Preferencias.urlServidor`). Con un teléfono por USB: `adb reverse tcp:8081 tcp:8081` y usar `http://localhost:8081`.

**Seguridad de red:** el release solo permite HTTP plano hacia `10.0.2.2`, `localhost` y `127.0.0.1` (`res/xml/network_security_config.xml`); todo lo demás debe ser HTTPS. El debug permite HTTP a cualquier host (`src/debug/res/xml/`).

### 3.2 API externa: Wikipedia REST (`es.wikipedia.org`, pública, sin clave)
| Llamada | Uso |
|---|---|
| `GET /w/rest.php/v1/search/title?q=…&limit=1` | Encuentra el artículo del tema |
| `GET /api/rest_v1/page/summary/{titulo}` | Trae el resumen y el enlace |

- Se envía un `User-Agent` que identifica la app (exigido por Wikimedia) y *timeouts* de 8 s.
- Solo viaja el texto que el alumno escribe; no se envía ningún dato personal ni de progreso.
- `WikipediaParser` interpreta el JSON (descarta páginas de desambiguación). Se muestra la atribución "Fuente: Wikipedia (CC BY-SA)".
- Es opcional: sin conexión muestra "No se pudo consultar Wikipedia…" y el resto sigue funcionando.

## 4. Formularios y validaciones (`ui/Validacion.kt`)
| Campo | Regla |
|---|---|
| Nombre (Bienvenida, Ajustes) | Opcional; si se escribe: 2–30 caracteres, solo letras (con tildes y ñ), espacios, guion y apóstrofo |
| Nota de un contenido | Máx. 500 caracteres |
| Reporte de error en una pregunta | Comentario opcional (mín. 5 si se escribe); obligatorio con el motivo "Otro" |
| Tema de "Saber más" | 3–60 caracteres |
| URL del servidor (Ajustes) | `http(s)://host[:puerto]`, puerto 1–65535; se normaliza con `/` final |

Los campos muestran el error bajo el campo (`isError` + `supportingText`), un contador de caracteres y bloquean el botón de guardar mientras no sean válidos.

## 5. Almacenamiento local
- **Room** (`AppDatabase`, versión 3): asignatura → unidad → contenido/pregunta/caso, resultados, anotaciones (favoritos y notas), simulacros, reportes. Esquemas exportados en `app/schemas/`; migraciones `MIGRACION_1_2` y `MIGRACION_2_3` (la 2→3 está probada en `MigracionRoomTest`).
- **SharedPreferences**: tema, tamaño de letra, nombre, meta diaria, recordatorio, posición de la burbuja, versión del contenido sincronizado.
- Copia de seguridad: exportar/importar JSON validado (`Respaldo`).

## 6. Pruebas
| Tipo | Ubicación | Qué cubre |
|---|---|---|
| Unitarias app | `app/src/test/` | Progreso y notas, trivia, modos de práctica, niveles, asistente, respaldo, widget, validaciones, parser y repositorio de Wikipedia |
| Unitarias backend | `backend/src/test/` | Servicio de contenido y arranque de Spring |
| Instrumentadas | `app/src/androidTest/` | Migración 2→3 de Room y componentes de UI |

Comandos: `./gradlew :app:testDebugUnitTest`, `cd backend && ./gradlew test`, `./gradlew connectedDebugAndroidTest` (emulador).
CI (`.github/workflows/ci.yml`): pruebas unitarias de app y backend y compilación de las instrumentadas.

## 7. APK firmado (release)
1. Los datos de firma van en `keystore.properties` y `keystore/esfocar-release.jks` (ninguno se sube a git).
2. `./gradlew :app:assembleRelease` → `app/build/outputs/apk/release/app-release.apk` (R8 y reducción de recursos activos).
3. Verificar: `apksigner verify --verbose --print-certs app-release.apk` (debe decir *Verifies*).
4. Instalar: `adb install -r app-release.apk`. Si había una versión *debug* instalada, desinstalarla antes (distinta firma).
> **Respaldar `keystore/` y `keystore.properties` fuera del repo.** Sin ellos no se pueden publicar actualizaciones con la misma clave.

## 8. Cómo ejecutar todo para la defensa
1. Abrir un emulador (o conectar un teléfono con depuración USB).
2. `cd backend && ./gradlew bootRun` (si se va a mostrar la sincronización).
3. `./gradlew installDebug` (o instalar el APK release) y abrir la app.
4. Plan de demostración (5 min): Bienvenida con validación → Inicio → Asignaturas → unidad → "Saber más" (API externa) → Trivia → Progreso → Inicio: "Sincronizar contenido" (microservicio) → Ajustes (tema) → modo avión (offline).

## 9. Preguntas probables en la defensa (dónde está la respuesta)
- *¿Cómo guardas el estado?* `ViewModel` + `StateFlow`; ver `TriviaViewModel`. Estado de UI inmutable (`data class`), la pantalla solo lo observa.
- *¿Qué pasa sin internet?* Room tiene todo; los servicios remotos devuelven `Error` y la UI muestra un aviso.
- *¿Cómo se valida un formulario?* `Validacion.kt` devuelve el mensaje o `null`; la pantalla lo pasa a `isError`/`supportingText` y deshabilita el botón.
- *¿Cómo se conecta al microservicio?* `ContenidoApi` (Retrofit) + `SyncRepository`; backend en `backend/`.
- *¿Cómo se calculan las notas?* `Constancia`/`ResultadoRepository`; truncadas a 2 decimales (4,95 ≠ 4,96).
- *¿Por qué `10.0.2.2`?* Es el `localhost` del PC visto desde el emulador.
