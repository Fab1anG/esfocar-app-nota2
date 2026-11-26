# Roadmap de ESFOCAR

Alcance: MVP académico (DSY1105). Offline-first, datos ficticios, el alumno no tiene cuenta y su progreso nunca sale del dispositivo. Quedan **fuera** de alcance: cuentas, sincronización de progreso, ranking social, IA externa y publicación en tiendas.

## Hecho
| Fase | Entregable |
|---|---|
| 0 | Análisis, historias de usuario, modelo de datos, dataset ficticio |
| 1 | Esqueleto Compose, Material 3, navegación, 6 pantallas |
| 2 | Room, repositorios, ViewModels, seed y resultados |
| 3 | Backend Spring Boot de solo lectura y sincronización de contenido |
| 4 / 4b–4j | Esfocarito, modos de práctica, racha, logros, favoritos y notas, repaso espaciado, simulacro, estadísticas, buscador, ajustes, recordatorio, exportar, copia de seguridad |
| ux | Rediseño visual, modo oscuro, transiciones |
| entrega | APK release firmado con R8, evidencia sin conexión |
| niveles | 7 grados de Carabineros según la racha |

## Fase 5 — Cierre y estabilización (rama `fase-5`)
- [x] `main` al día; README corregido.
- [x] CI en GitHub Actions (`.github/workflows/ci.yml`).
- [x] Esquema de Room exportado (`app/schemas/`) para poder probar migraciones.
- [x] Ajustes agrupado, ancho máximo en tabletas, ícono de racha.
- [x] Caso, Favoritos, Simulacro y Bienvenida con el estilo nuevo.
- [x] Contraste AA (colores de acierto/error en modo oscuro corregidos) y objetivos táctiles de 48 dp.
- [ ] Probar en teléfono real y con TalkBack (requiere dispositivo: lo hace el equipo).

## Fase 6 — Calidad pedagógica (hecha en `fase-5`)
- [x] "Mis errores" ordenado por frecuencia.
- [x] Explicación de las otras alternativas (ya estaba en el dataset).
- [x] Fuente en cada contenido (Room v3).
- [x] Temas débiles con botón "Estudiar".
- [x] Reportar error en una pregunta (se guarda en el dispositivo y se comparte desde Ajustes).
- [ ] Pendiente de la institución: reemplazar el contenido de ejemplo por el oficial.

## Fase 7 — Asistente más tolerante (hecha en `fase-5`)
- [x] Sinónimos y tolerancia a errores de tipeo, sin IA externa (distancia de edición sobre palabras clave).

## Fase 8 — Gamificación y arte
- Sprites por grado (arte del usuario; se cambian en `NivelUi.kt`).
- Revisar umbrales de grados con uso real.
- [x] Widget de inicio con la racha y el repaso del día (RemoteViews).
- Widget con Glance/Compose y colocación probada en un launcher.

## Optimización (transversal)
- [x] Dos copias del dataset: una prueba del backend exige que sean idénticas.
- [x] Esquemas de Room exportados; migración 2→3 probada en emulador.
- [x] Tokens de espaciado y formas compartidos (`Dimens.kt`); falta migrar las pantallas restantes.
- [x] Partir `EsfocarNavHost.kt` por secciones.
- Revisar recomposiciones en Inicio y Trivia; índices de Room validados con `EXPLAIN QUERY PLAN`.
- [x] Pruebas instrumentales: migración 2→3 de Room y componentes de Compose.
- Pruebas de UI de punta a punta y cobertura; ejecutar las instrumentadas en CI (requiere emulador).
- Respaldar `keystore/` fuera del repo.

## Riesgos
1. El contenido es ficticio; el oficial depende de la institución.
2. Falta probar en un teléfono real.
3. La clave de firma no está en git: si se pierde, no hay actualizaciones firmadas.
