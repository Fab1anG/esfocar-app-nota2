# Pendientes de ESFOCAR

Lista viva de lo que falta. Se actualiza a medida que aparecen ideas. Última revisión: 2026-11-26.

## UI/UX (rama `fase-ux`)

### Por rediseñar
- [x] Chat del asistente: burbujas más cuidadas, sugerencias rápidas como botones, texto seleccionable y botón de enviar relleno.
- [x] Ajustes agrupado con encabezados (Apariencia, Estudio, Datos).
- [x] Caso: tarjeta de situación, barra inferior fija y mascota compacta (componente `MascotaCompacta`).
- [x] Favoritos y notas: entrada escalonada y estado vacío con botón "Explorar contenidos".
- [x] Simulacro: navegación en barra inferior fija y títulos de sección del resultado.
- [x] Bienvenida: se desplaza con letra grande o pantalla baja, el teclado no tapa el campo, páginas accesibles.

### Detalles por pulir
- [x] Ícono de racha muy tenue con 0 días (opacidad 0,45 → 0,75).
- [x] Estados vacíos y de error coherentes: `EstadoVacio` y `EstadoCargando` (Caso, Contenido, Favoritos, Simulacro, Trivia, Buscar).
- [x] Diseño adaptativo: ancho máximo de 840 dp, centrado (tabletas y horizontal).
- [x] Tokens de espaciado y formas (`ui/theme/Dimens.kt`), usados en los componentes compartidos y en el chat.
  - Pendiente: migrar los valores sueltos (`16.dp`, `12.dp`) de las demás pantallas al ir tocándolas.
- [x] Contraste AA medido: los textos con `alpha` cumplen; el verde/rojo de acierto y error fallaban en modo oscuro y ahora usan `aciertoColor()`/`errorColor()`. Falta revisar con la letra al máximo.
- [x] Tamaños táctiles de 48 dp revisados (filas de 54 dp o más; chips y botones de Material ya los garantizan).
- [x] Burbuja de Esfocarito: se atenúa al hacer scroll y vuelve sola (0,9 s después).

### Por probar
- [ ] Probar en un teléfono real (hasta ahora solo en emulador Pixel_API35). Requiere dispositivo.
- [ ] Probar el flujo completo del simulacro y los resultados (a mano; no hay prueba de UI de punta a punta).
- [ ] Probar con TalkBack las alternativas de Trivia. Requiere dispositivo.

## Funcionalidad (ideas previas)
- [x] CI en GitHub Actions (`.github/workflows/ci.yml`).
- [x] Modo "mis errores": Repasar falladas ahora va de la más fallada a la menos.
- [x] Explicación de las otras alternativas: ya existía (81 de 81 alternativas con retroalimentación).
- [x] Fuente en cada contenido (Room v3, dataset v5). Hoy dice "material de ejemplo (ficticio)"; reemplazar al llegar el contenido oficial.
- [x] Reportar error en una pregunta (se guarda en el teléfono; se comparte desde Ajustes).
- [x] Temas débiles con botón "Estudiar" en Progreso.
- [x] Asistente: sinónimos y tolerancia a errores de tipeo (distancia de edición).
- [x] Pruebas instrumentadas (`app/src/androidTest`): migración 2→3 de Room y componentes de UI. Se ejecutan con `./gradlew connectedDebugAndroidTest` (emulador o teléfono).
  - Pendiente: prueba de UI de punta a punta (simulacro) y migración 1→2 (no hay esquema `1.json`).
- [x] Widget de pantalla de inicio con la racha, la meta diaria y el repaso del día (`widget/ProgresoWidget.kt`). Se refresca al salir de la app y cada 30 min.
  - Pendiente: verlo colocado en un launcher (solo se comprobó que el sistema lo registra) y una versión con Glance/Compose.

## Ideas del usuario
- [x] **Niveles de Esfocarito según la racha** (hecho en `fase-niveles`, 2026-10-16): 7 grados: Carabinero (0), Cabo 2° (3), Cabo 1° (7), Sargento 2° (14), Sargento 1° (21), Suboficial (30) y Suboficial Mayor (60 días). Se conserva el grado más alto alcanzado (mejor racha). Insignias dibujadas en código; si más adelante hay sprites en pixel art por grado, se cambian en `NivelUi.kt`.
  - Pendiente: sprites propios por nivel (arte del usuario), y revisar los umbrales con uso real.

## Hecho en el cierre (2026-11-26)
- [x] Sincronización con el backend probada en emulador: versión nueva (descarga e importa), ya actualizado y servidor caído (aviso, sin bloquear el estudio).
- [x] Corregido el doble relleno de insets: el contenido de las pantallas con barra inferior se cortaba ~22 dp antes de la barra.
- [x] `EsfocarNavHost.kt` partido en `EsfocarNavHost.kt` (estructura), `GrafoNavegacion.kt` (rutas) y `BarraInferior.kt`.
- [x] Alternativas mezcladas en trivia, simulacro y casos: el dataset trae la correcta siempre en la A (27 de 27 preguntas y 8 de 8 casos). Se mezcla al armar la sesión (`conAlternativasMezcladas`), con pruebas en `MezclaAlternativasTest`.
- [x] Índices de Room revisados: las claves foráneas y `resultado` ya los tienen; no hizo falta cambiar nada.

## Hecho en `fase-entrega` (2026-10-16)
- [x] APK release firmado, con R8 y reducción de recursos (ver `docs/ENTREGA.md`).
- [x] Evidencia de funcionamiento sin conexión (`docs/evidencia/`).
- [x] Pruebas unitarias de la lógica de Trivia y de los niveles (16 casos nuevos; en total 73, todos pasan).

## Hecho en `fase-ux`
- [x] Insignias legibles en modo oscuro (antes, dorado claro sobre verde claro).
- [x] Cabecera con degradado y filete dorado; superficies con niveles.
- [x] Transiciones de navegación y barra inferior con íconos rellenos/contorno.
- [x] Inicio: acción principal, aviso de falladas, accesos en cuadrícula, entrada escalonada.
- [x] Asignaturas desplegables con anillo de progreso; Practicar con insignias.
- [x] Trivia: botón fijo, mascota compacta, confirmación al salir, accesibilidad, vibración, resumen de falladas.
- [x] Estilo unificado en Progreso, Contenido, Ajustes, Buscar y Simulacro.
- [x] Burbuja de Esfocarito fuera de Inicio; tarjetas sin sombra sucia.
