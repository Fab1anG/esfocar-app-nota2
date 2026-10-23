# ESFOCAR – App de estudio y autoevaluación

Aplicación móvil Android (Kotlin + Jetpack Compose + Material 3) para la Escuela de Formación de Carabineros (ESFOCAR). Esta entrega corresponde al **Encargo con presentación (Nota 2)** de DSY1105 – Desarrollo de Aplicaciones Móviles.

> Alcance de esta entrega: base de la app con registro, inicio/cierre de sesión y gestión de documentos (PDF y Word). Trivia, rúbricas y asistente IA quedan para siguientes entregas.

## Integrantes

- Fabian Godoy
- (agregar integrantes del equipo)

## Cómo ejecutar

1. Instalar **Android Studio** (Ladybug 2024.2 o superior) con JDK 17.
2. `File > Open` y elegir esta carpeta; esperar la sincronización de Gradle (descarga dependencias y crea el wrapper si falta).
3. Crear/usar un emulador (API 26+) o un teléfono con depuración USB.
4. Ejecutar la configuración **app** (▶).
5. Pruebas unitarias: `./gradlew test` (validadores y hash de contraseñas).

## Cumplimiento de requerimientos

| Requerimiento | Dónde se cumple |
|---|---|
| Diseño visual con Material 3 | `ui/theme/` (esquema de color verde/amarillo, claro y oscuro) y componentes M3 en todas las vistas (Scaffold, TopAppBar, NavigationBar, Drawer, Cards, FAB, diálogos, Snackbar) |
| Formularios validados | `LoginScreen`, `RegisterScreen`; reglas en `util/Validators.kt`; errores por campo, indicador de fortaleza de contraseña y checkbox de términos |
| Navegación funcional | `ui/AppRoot.kt` + `ui/navigation/Routes.kt` (Navigation Compose, pila limpia en login/logout, estado guardado entre pestañas) |
| Gestión de estado | ViewModels con `StateFlow` + `UiState` (`LoginViewModel`, `RegisterViewModel`, `SessionViewModel`, `DocumentsViewModel`); UI con `collectAsStateWithLifecycle` |
| Almacenamiento local | Room (`data/local/`: usuarios y documentos), SharedPreferences para la sesión (`SessionManager`) y archivos en el almacenamiento privado de la app |
| Uso de recursos nativos (archivos PDF/Word) | Selector del sistema (`ActivityResultContracts.OpenDocument`), `PdfRenderer` para ver PDF dentro de la app, `FileProvider` + `Intent.ACTION_VIEW` para abrir Word con otra app |
| Animaciones | Entrada escalonada (`StaggeredItem`), transiciones entre pantallas, barras que aparecen/desaparecen, reordenamiento de la lista (`animateItem`), barra de fortaleza animada, burbuja flotante del asistente |

### Vistas y funciones pedidas

| Pedido | Implementación |
|---|---|
| Menú | Menú lateral (`ModalNavigationDrawer`) en `AppRoot.kt` |
| Barra superior e inferior | `CenterAlignedTopAppBar` y `NavigationBar` (Inicio · Documentos · Perfil) |
| Registrar usuarios | `RegisterScreen` |
| Iniciar sesión | `LoginScreen` |
| Cierre de sesión | `LogoutScreen` (confirmación), accesible desde menú, barra superior y perfil |
| Cargar documentos | `DocumentsScreen` → botón «Cargar documento» (PDF, DOC, DOCX, máx. 20 MB) |
| Visualizar documentos | `DocumentViewerScreen` (PDF en la app; Word con app externa) |
| Eliminar documentos | Botón de papelera con diálogo de confirmación; borra archivo y registro |

> «En un futuro: rúbricas» → el modelo `DocumentEntity` y las pantallas quedaron genéricos para reutilizarse con rúbricas.

## Arquitectura

```
cl.esfocar.app
├── data/            AppContainer (inyección manual), SessionManager
│   ├── local/       Room: entidades, DAOs y AppDatabase
│   └── repository/  AuthRepository, DocumentRepository
├── ui/
│   ├── theme/       Color.kt, Theme.kt (Material 3)
│   ├── navigation/  Routes.kt
│   ├── components/  AppTextField, StaggeredItem, AssistantBubble
│   ├── auth/        Login, Registro, Logout + ViewModels
│   ├── home/        Inicio y Perfil
│   ├── documents/   Lista, visor, PdfPages + ViewModel
│   └── AppRoot.kt   Drawer + barras + NavHost
└── util/            Validators, PasswordHasher, FileUtils
```

Patrón: **MVVM** con flujo de datos unidireccional (UI → ViewModel → Repository → Room/archivos → StateFlow → UI).

La navegación se guía por la sesión: al iniciar sesión o registrarse el `SessionManager` cambia y `AppRoot` lleva al usuario a Inicio; al cerrar sesión lo devuelve a Login limpiando la pila.

## Decisiones y limitaciones conocidas

- Las contraseñas se guardan con hash SHA-256 + sal, solo en el dispositivo (sin backend). Para producción se usaría un KDF (PBKDF2/Argon2) y autenticación en servidor.
- Los archivos se **copian** al almacenamiento privado de la app, por lo que siguen disponibles aunque el original se mueva o borre.
- La paleta es provisoria hasta recibir el manual de marca de ESFOCAR.
- La burbuja del asistente es un marcador de posición; después se reemplazará por el sprite del carabinerito.

## Flujo de trabajo (Git)

- Rama `main`: siempre estable. Cada tarea del tablero en una rama `feature/<tarea>`.
- Commits pequeños en español, en imperativo (`Agrega validación de correo`).
- Pull Request hacia `main` con revisión de otro integrante.

Más detalle de GitHub y Trello en [`docs/GITHUB_Y_TRELLO.md`](docs/GITHUB_Y_TRELLO.md). Guion de la defensa en [`docs/GUION_PRESENTACION.md`](docs/GUION_PRESENTACION.md).
