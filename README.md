# Laucher LuX

Proyecto Android nativo Kotlin/Jetpack Compose de launcher y asistente. Incluye pantallas Android/iOS-style, temas, gestos, burbuja flotante, voz/TTS, IA interna, Gemini, aceleración, escudo del dispositivo, persistencia y orquestador.

## Requisitos
- Android Studio, JDK 17, Android SDK Platform 36 y Build Tools 36.
- Android 7.0 (API 24) o superior.
- Red para resolver dependencias y servicios remotos opcionales.

## Compilar
No se encontró el script `gradlew` ni `gradle-wrapper.jar`; el repositorio solo contiene `gradle-wrapper.properties`. Abre en Android Studio y regenera el wrapper, o instala Gradle compatible:
```bash
gradle clean assembleDebug
gradle test
gradle lint
``
Salida: `app/build/outputs/apk/debug/app-debug.apk`.

## Configuración
Revisa `.env.example` y coloca claves privadas en `.env` local o GitHub Secrets. No guardes credenciales reales en Git. Verifica configuración de Gemini y del endpoint local antes de probar esas integraciones.

## Funciones
El inventario principal está en `app/src/main/java/com/example`, especialmente `audio`, `hardware`, `ui/screens` y `data`. Prueba permisos especiales (accesibilidad/overlay/arranque) desde Ajustes Android y confirma sus restricciones por versión.

## Release
Usa un keystore de publicación persistente mediante `KEYSTORE_PATH`, `STORE_PASSWORD` y `KEY_PASSWORD`. Conserva el certificado original para que las actualizaciones sean compatibles.
