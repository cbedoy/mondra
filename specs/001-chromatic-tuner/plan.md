# Implementation Plan: Afinador Cromático

**Branch**: `001-chromatic-tuner` | **Date**: 2026-04-22 | **Spec**: [spec.md](./spec.md)  
**Input**: Feature specification from `/specs/001-chromatic-tuner/spec.md`

## Summary

Implementar un afinador cromático nativo para Android que capture audio del micrófono en tiempo real, detecte la frecuencia fundamental mediante el algoritmo YIN, y la presente al músico con nombre de nota, frecuencia en Hz y desviación en cents a través de una UI con aguja animada construida en Jetpack Compose.

## Technical Context

**Language/Version**: Kotlin 1.9+ / JVM 11  
**Primary Dependencies**: Jetpack Compose (BOM actual), AndroidX Lifecycle, AudioRecord (Android SDK nativo), Material3  
**Storage**: N/A — sin persistencia de datos  
**Testing**: JUnit4 (unit), AndroidTest + Espresso (instrumentado), Compose UI Test  
**Target Platform**: Android API 24+ (minSdk = 24, targetSdk = 36)  
**Project Type**: Mobile app — pantalla única, sin backend  
**Performance Goals**: Latencia de detección < 200 ms; UI a 60 fps; actualización de nota < 300 ms tras cambio de tono  
**Constraints**: Permiso `RECORD_AUDIO` obligatorio en runtime; operación completamente offline; sin uso en segundo plano (v1)  
**Scale/Scope**: App de pantalla única; ~5 clases/objetos de dominio; sin base de datos

## Constitution Check

La constitución del proyecto (`constitution.md`) está en formato de plantilla sin principios definidos todavía — no existen gates formales que evaluar. Se aplicarán buenas prácticas estándar de Android:

| Principio implícito | Estado |
|---------------------|--------|
| Separación de responsabilidades (lógica de audio vs. UI) | ✅ Cumplido por diseño |
| Permisos mínimos necesarios (`RECORD_AUDIO` únicamente) | ✅ Cumplido |
| Sin dependencias innecesarias (no se agrega DSP externa) | ✅ Cumplido |
| Testabilidad de la lógica de dominio | ✅ PitchDetector es pura (sin Android SDK) |

## Project Structure

### Documentation (this feature)

```text
specs/001-chromatic-tuner/
├── plan.md              # Este archivo
├── research.md          # Decisiones técnicas de Phase 0
├── data-model.md        # Entidades y flujo de datos
├── quickstart.md        # Guía de arranque rápido
├── contracts/
│   └── ui-contracts.md  # Contratos de composables públicos
└── tasks.md             # Generado por /speckit-tasks (aún no creado)
```

### Source Code

```text
app/src/main/java/com/mx/mondra/
├── MainActivity.kt                     # Entry point, solicitud de permiso
├── tuner/
│   ├── domain/
│   │   ├── PitchDetector.kt            # Algoritmo YIN — lógica pura, sin Android SDK
│   │   ├── NoteResolver.kt             # Frecuencia → nota + cents, lógica pura
│   │   └── TunerModels.kt              # Data classes: PitchReading, TunerState
│   ├── audio/
│   │   └── AudioCaptureManager.kt      # AudioRecord wrapper, produce Flow<FloatArray>
│   ├── ui/
│   │   ├── TunerScreen.kt              # Composable raíz de la pantalla
│   │   ├── TunerNeedle.kt              # Indicador visual animado (aguja/barra)
│   │   └── TunerViewModel.kt           # ViewModel: conecta audio con UI state
│   └── di/
│       └── TunerModule.kt              # Fábrica manual (sin Hilt en v1)

app/src/test/java/com/mx/mondra/
├── tuner/domain/
│   ├── PitchDetectorTest.kt
│   └── NoteResolverTest.kt

app/src/androidTest/java/com/mx/mondra/
└── tuner/ui/
    └── TunerScreenTest.kt
```

**Structure Decision**: App de módulo único (Option 1 adaptada para Android). Toda la lógica del afinador vive bajo `app/src/main/java/com/mx/mondra/tuner/` organizada por capa (domain / audio / ui).

## Complexity Tracking

No se registran violaciones a la constitución. No aplica.