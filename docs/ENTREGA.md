# Entrega: APK release y evidencia sin conexión

## APK firmado en modo release
- Configuración: `app/build.gradle.kts` (bloque `signingConfigs` y `buildTypes.release`, con R8 y reducción de recursos activos).
- Los datos de firma están en `keystore.properties` y `keystore/esfocar-release.jks`. **Ninguno se sube a git** (ver `.gitignore`). Hay que respaldarlos aparte: sin ellos no se pueden publicar actualizaciones firmadas con la misma clave.
- La clave de este repositorio se generó el 2026-11-26 (la anterior no estaba en la copia de trabajo). Un APK firmado con la clave anterior no se puede actualizar con esta.
- Generar el APK: `./gradlew :app:assembleRelease` → `app/build/outputs/apk/release/app-release.apk` (~1,9 MB).
- Verificar la firma: `apksigner verify --verbose --print-certs app-release.apk` (resultado: *Verifies*, esquema v2).
- Se instaló y probó en el emulador Pixel_API35 (Android 15) con R8 activo: arranca, carga el contenido de Room y responde trivias sin errores.

## Funcionamiento sin conexión (modo avión)
Probado con el APK release, con modo avión, Wi-Fi y datos desactivados:
- `docs/evidencia/offline-1-inicio.png`: Inicio con el contenido cargado (ícono de avión en la barra de estado).
- `docs/evidencia/offline-2-trivia.png`: Práctica aleatoria respondida, con retroalimentación inmediata.

El contenido se importa a Room la primera vez desde un JSON embebido en la app; la sincronización con el backend Spring Boot es opcional y falla sin afectar el estudio.
