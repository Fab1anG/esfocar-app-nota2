# ESFOCAR — App de repaso y autoevaluación

MVP académico para la **Escuela de Formación de Carabineros (ESFOCAR)**
(DSY1105 — Desarrollo de Aplicaciones Móviles, Duoc UC).

App móvil de repaso, autoevaluación (trivia) y análisis de casos que
complementa el estudio de los estudiantes en formación, pensada para funcionar
**offline-first** (incluso sin conectividad).

> Solo se usan **datos ficticios/sintéticos**. No hay nombres, RUT, correos ni
> fotografías reales, ni conexión a sistemas internos de la institución.

> Documentación técnica completa (pauta, arquitectura, servicios, validaciones, pruebas, APK y guía de defensa): [`docs/DOCUMENTACION_TECNICA.md`](docs/DOCUMENTACION_TECNICA.md).

## Estado por fases

- [x] **Fase 0** — Análisis y diseño (historias de usuario, modelo de datos, dataset ficticio).
- [x] **Fase 1** — Interfaz: proyecto Kotlin/Compose que compila, tema Material 3
      con la paleta institucional, navegación funcional y 6 pantallas con datos
      de ejemplo hardcodeados.
- [x] **Fase 2** — Lógica y persistencia local (Room): `AppDatabase` desde la
      `Application`, repositorios, ViewModels, datos reales desde Room, carga
      inicial del dataset ficticio y guardado de resultados.
- [x] **Fase 3** — Backend Spring Boot (`backend/`) + sincronización de contenido
      con Retrofit (HU-07).
- [x] **Fase 4** — Pulido visual y funcional, asistente **Esfocarito** (chat offline),
      modos de práctica (HU-08/09/10) y pruebas unitarias.
- [x] **Fase 5 (entrega)** — APK firmado en modo release con R8 (ver `docs/ENTREGA.md`), niveles de Esfocarito y rediseño UX.
- [x] **Fase 5 (cierre)** — estabilización, CI, calidad pedagógica, asistente más tolerante, widget de inicio, chat rediseñado y pruebas instrumentadas (ver `docs/ROADMAP.md` y `PENDIENTES.md`; queda lo que requiere dispositivo físico).

### Fase 2 — lo implementado

- `EsfocarApplication` instancia `AppDatabase` y puebla Room la primera vez
  desde `assets/dataset_ficticio.json` (`ContenidoImporter`).
- `CatalogoRepository` (contenido) y `ResultadoRepository` (respuestas y progreso).
- Un `ViewModel` por pantalla; las pantallas ya no usan datos hardcodeados.
- Cada respuesta de trivia/caso se guarda como `Resultado`. El progreso por
  asignatura se calcula desde los resultados (ítem respondido = al menos una
  respuesta; correcto según la más reciente), no se almacena.
- Las notas se muestran con 2 decimales **truncados** (4.95 ≠ 4.96).

### Fase 3 — lo implementado

- `backend/`: microservicio Spring Boot (Kotlin) de solo lectura con
  `GET /api/v1/version` y `GET /api/v1/contenido`. Sirve el dataset ficticio
  (`contenido.json`, versión 4) como DTOs; nunca recibe resultados de alumnos.
- La app consulta la versión y, si hay una más nueva, descarga e importa el
  contenido a Room (upsert, ids estables). Los resultados no se tocan.
- Botón "Sincronizar contenido" en Inicio. Sin conexión o con el servidor caído
  solo muestra un aviso: estudiar y autoevaluarse nunca se bloquea.
- El permiso `INTERNET` se usa para esto y para la consulta opcional a la API pública de Wikipedia ("Saber más" en cada unidad; solo viaja el tema que el alumno escribe); el HTTP plano está permitido
  únicamente en `debug` (emulador → `http://10.0.2.2:8081/`).

### Fase 4 — lo implementado

- **Esfocarito**, la mascota/asistente: carabinero en pixel art con 6 poses, animado
  (respira y "salta" al reaccionar). En Trivia y Casos aparece completo a la izquierda
  y reacciona a cada respuesta; en el resto de la app es una burbuja flotante que abre el chat.
- **Chat del asistente** 100 % offline y parametrizado (sin IA externa, como indica el caso
  para el MVP): responde sobre el contenido real de Room, cuenta el progreso y las notas
  (2 decimales sin aproximar), ofrece atajos y toma preguntas de práctica dentro de la
  conversación guardando el resultado.
- **Practicar**: práctica aleatoria (HU-10, hasta 30 preguntas como el examen real),
  repaso de falladas (HU-09) y filtro por dificultad (HU-08).
- **Burbuja movible**: se arrastra a cualquier lugar. Al agarrarla se sujeta el gorro, se agranda
  y se balancea; al soltarla saluda, rebota y se acomoda en el borde más cercano (sin textos).
  Un toque abre el chat y recuerda su posición.
- Inicio rediseñado (hero con degradado institucional), alternativas con letras, íconos y
  colores animados, pantalla de resultado con nota, anillos de progreso por asignatura.
- El asistente **no inventa**: si el tema no está en el material cargado, lo dice y muestra
  de qué sí puede hablar. Contenido de ejemplo sobre la función del carabinero y los
  principios de actuación (se reemplazará por el proyecto educativo oficial de ESFOCAR).
- Pruebas unitarias: progreso/notas, modos de práctica y motor del asistente.
- **Widget de inicio** con la racha, la meta diaria y el repaso del día (se agrega desde el selector de widgets del launcher).

### Fase 4 (extensión) — constancia, evaluación y experiencia de uso

Todo se guarda y se calcula **en el dispositivo**; el backend sigue sin recibir datos del alumno.
Las versiones de Room pasan a 2 con una migración que no toca los resultados existentes.

- **Racha y meta diaria** (10 ejercicios) y **7 logros**, derivados de los resultados
  (sin tablas extra). Esfocarito celebra al cumplir la meta.
- **Favoritos y notas propias** en cada contenido, con pantalla "Favoritos y notas".
  Sin clave foránea a propósito: la sincronización reemplaza contenido y borraría las notas.
- **Repaso del día** (repetición espaciada): una pregunta fallada vuelve a los 1, 3 y 7 días;
  los aciertos hechos antes de tiempo no adelantan el plan. "Repasar falladas" sigue igual.
- **Simulacro cronometrado**: hasta 30 preguntas en 45 minutos, sin retroalimentación,
  navegación entre preguntas y nota final por asignatura; las sin responder cuentan como
  incorrectas. Queda un historial en Progreso.
- **Estadísticas**: evolución de la nota por día, unidades más débiles y más fuertes
  (umbral 60 %) y simulacros recientes.
- **Buscador** en contenidos, preguntas y casos (sin distinguir tildes ni mayúsculas).
- **Ajustes**: tema automático/claro/oscuro, tamaño de letra (4 niveles) y nombre.
- **Recordatorio de estudio**: notificación local diaria a la hora elegida (alarma inexacta,
  sin permisos especiales; se reagenda al reiniciar). Pide `POST_NOTIFICATIONS` solo al activarlo.
- **Bienvenida** de 3 pantallas con el nombre del alumno para el saludo.
- **Compartir progreso** como imagen (PNG) o PDF.
- **Meta diaria configurable** (5, 10, 15 o 20 ejercicios) y **mensajes de Esfocarito** en Inicio
  según el día: meta cumplida, racha en riesgo, cuánto falta, etc.
- **Simulacro por asignatura**: se elige "Todas" o una asignatura; el tiempo es proporcional
  (1,5 min por pregunta, 30 preguntas = 45 min).
- **Copia de seguridad**: exportar/importar el progreso, simulacros, favoritos y notas como JSON
  (validado antes de importar; el archivo nunca se envía al servidor) y **reiniciar** el progreso
  con confirmación.
- Accesibilidad: descripciones de contenido, objetivos táctiles de 48 dp, roles en las
  opciones del simulacro y acción de TalkBack en la burbuja del asistente.

## Stack

| Capa | Tecnología |
| --- | --- |
| Lenguaje / UI | Kotlin, Jetpack Compose, Material Design 3 |
| Arquitectura | MVVM (Composables + ViewModels, repositorios en `data/`) |
| Persistencia local | Room / SQLite — fuente de verdad, offline-first |
| Backend remoto | Microservicio Spring Boot |
| Consumo remoto | Retrofit: backend propio (contenido) y API externa de Wikipedia; nunca se envían resultados del alumno |
| Pruebas | JUnit + coroutines-test |
| Build | Gradle Kotlin DSL, minSdk 26, compileSdk 34, JDK 17 |

## Estructura de paquetes

```
app/src/main/java/com/duoc/esfocar/app/
├── MainActivity.kt
├── EsfocarApplication.kt   (Room + seed + repositorios)
├── ui/
│   ├── theme/        Color.kt, Type.kt, Theme.kt (Material 3)
│   ├── navigation/   Screen.kt, EsfocarNavHost.kt
│   ├── components/   AssistantMascot.kt, CommonUi.kt
│   ├── AppViewModel.kt
│   └── screens/      home, asignaturas, contenido, practicar, trivia, caso, progreso,
│                     asistente (chat) — cada una con su ViewModel
└── data/
    ├── local/        entity/, dao/, relation/, AppDatabase.kt, ContenidoImporter.kt, remote/ContenidoApi.kt
    └── repository/   CatalogoRepository, ResultadoRepository, Modelos.kt
```

## Backend (Fase 3)

```bash
cd backend
./gradlew bootRun        # http://localhost:8081  (puerto configurable con PORT)
./gradlew test
```

Con el emulador de Android, la app llega al backend en `http://10.0.2.2:8081/`
(`BASE_URL`). **`10.0.2.2` solo existe en el emulador**: en un teléfono físico la
sincronización fallará hasta que apuntes a otra dirección. Opciones:

- Compilar con `./gradlew assembleDebug -PbaseUrl=http://192.168.1.50:8081` (IP de tu PC en
  la red; solo el APK *debug* permite HTTP plano) o guardar `esfocar.baseUrl=...` en
  `local.properties`.
- Publicar el backend con HTTPS y usar esa URL (válida también en *release*).
- Cambiarla sin recompilar en *Ajustes → Servidor de contenido*.

La app **no necesita el servidor para funcionar**: el contenido viene empaquetado y la
sincronización es opcional. "Saber más" (Wikipedia) guarda los temas consultados para verlos sin internet.

## Paleta institucional

| Color | Hex | Uso |
| --- | --- | --- |
| Verde Carabineros | `#0B4228` / `#07301D` | Primario institucional |
| Dorado / escudo | `#C9971F` | Secundario y acentos |

> El manual de marca oficial (Pantone exactos) aún no ha sido enviado; los hex
> son una aproximación.

## Compilar

Requisitos: JDK 17 y Android SDK (plataforma 34).

```bash
./gradlew assembleDebug
```

Para instalar en un dispositivo/emulador:

```bash
./gradlew installDebug
./gradlew testDebugUnitTest
./gradlew connectedDebugAndroidTest   # pruebas instrumentadas (migración de Room y UI); requiere emulador o teléfono
```
