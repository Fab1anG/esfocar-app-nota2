# Guion de presentación (≈ 5 minutos)

Preparar antes: emulador abierto, app instalada **sin sesión**, un PDF y un Word de prueba en el almacenamiento del emulador (arrastrarlos a la ventana del emulador), repositorio y tablero abiertos en el navegador.

| Min | Qué mostrar | Qué decir (requerimiento que cubre) |
|---|---|---|
| 0:00 | Pantalla de **Login** | Diseño Material 3 con la paleta de la escuela; animación de entrada |
| 0:30 | Probar enviar vacío y con correo inválido | **Formularios validados**: mensajes por campo |
| 1:00 | Ir a **Registro**: contraseña débil → fuerte, contraseñas distintas, sin aceptar términos, luego completar | Validaciones, indicador animado de fortaleza, **almacenamiento local** (Room) |
| 1:45 | Entra a **Inicio** | **Navegación funcional** (guiada por sesión), **gestión de estado** (ViewModel + StateFlow), animaciones escalonadas |
| 2:15 | Abrir **menú lateral**, usar **barra inferior** y **barra superior** | Menú, barra superior e inferior |
| 2:45 | **Documentos → Cargar documento** (un PDF y un Word) | **Recurso nativo**: selector de archivos del sistema; copia al almacenamiento privado |
| 3:30 | **Visualizar** el PDF (scroll) y el Word («Abrir con otra app») | `PdfRenderer` y `FileProvider` |
| 4:00 | **Eliminar** un documento (diálogo de confirmación) | Elimina archivo y registro; lista animada |
| 4:20 | **Cerrar sesión**, cerrar y reabrir la app, volver a iniciar sesión | Cierre de sesión con confirmación; los datos persisten |
| 4:40 | Mostrar **GitHub** (commits, profesor como colaborador) y **Trello** (tablero, profesor) | Organización del equipo |
| 5:00 | Cierre | Próximos pasos: trivia, rúbricas (reutilizando documentos) y asistente carabinerito |

## Preguntas probables y respuestas cortas

- **¿Dónde se guardan los datos?** Usuarios y metadatos de documentos en Room (SQLite); la sesión en SharedPreferences; los archivos en el almacenamiento privado de la app.
- **¿Cómo se maneja el estado?** Cada pantalla tiene un ViewModel con un `UiState` en `StateFlow`; la UI lo observa con `collectAsStateWithLifecycle` y envía eventos de vuelta al ViewModel.
- **¿Cómo funciona la navegación tras login/logout?** `AppRoot` observa la sesión: cuando cambia, navega a Inicio o a Login limpiando la pila de pantallas.
- **¿Por qué copiar el archivo?** Para no depender de permisos persistentes ni de que el archivo original siga existiendo.
- **¿Son seguras las contraseñas?** Se guardan con hash y sal; al no haber backend es una solución local para esta etapa.
