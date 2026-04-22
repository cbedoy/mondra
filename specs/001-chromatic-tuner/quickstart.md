# Quickstart: Afinador Cromático

**Feature**: 001-chromatic-tuner | **Date**: 2026-04-22

## Prerequisitos

- Android Studio Ladybug o superior
- JDK 11+
- Dispositivo físico o emulador con API 24+ (el emulador puede usar micrófono del host)

## Arranque del proyecto

```bash
# Clonar y abrir en Android Studio
git clone <repo>
cd Mondra
git checkout 001-chromatic-tuner

# Build desde línea de comandos
./gradlew assembleDebug

# Instalar en dispositivo conectado
./gradlew installDebug
```

## Dependencias a agregar

En `app/build.gradle.kts`, agregar las siguientes dependencias antes de implementar:

```kotlin
dependencies {
    // ViewModel + Lifecycle (para StateFlow y repeatOnLifecycle)
    implementation("androidx.lifecycle:lifecycle-viewmodel-compose:2.8.x")
    implementation("androidx.lifecycle:lifecycle-runtime-compose:2.8.x")

    // Coroutines (para Flow de audio)
    implementation("org.jetbrains.kotlinx:kotlinx-coroutines-android:1.8.x")

    // Tests de dominio (sin Android SDK)
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-test:1.8.x")
}
```

> Nota: Las versiones exactas se resuelven al momento de implementar usando el BOM de AndroidX o la última versión estable disponible.

## Permisos en AndroidManifest.xml

```xml
<uses-permission android:name="android.permission.RECORD_AUDIO" />
```

## Flujo de desarrollo sugerido

1. **Domain first**: Implementar y testear `PitchDetector` y `NoteResolver` (Kotlin puro, sin Android).
2. **Audio layer**: Implementar `AudioCaptureManager` con `AudioRecord`.
3. **ViewModel**: Conectar audio con `StateFlow<TunerState>`.
4. **UI**: Implementar `TunerScreen` y `TunerNeedle`.
5. **Permisos**: Integrar solicitud en `MainActivity`.

## Tests rápidos

```bash
# Tests unitarios de dominio (rápido, sin emulador)
./gradlew test

# Tests instrumentados (requiere dispositivo/emulador)
./gradlew connectedAndroidTest
```

## Verificación manual

1. Abre la app → acepta permiso de micrófono
2. Toca La en un instrumento (o reproduce 440 Hz desde un generador de tonos online)
3. Verifica que aparece: **A4 | 440.0 Hz | 0 cents** con aguja centrada en verde
4. Sube ligeramente el tono → aguja debe moverse a la derecha y cambiar a amarillo/rojo