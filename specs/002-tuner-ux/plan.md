# Implementation Plan: Chromatic Tuner UX Improvements

**Branch**: `002-tuner-ux` | **Date**: 2026-04-22 | **Spec**: [spec.md](./spec.md)  
**Input**: Feature specification from `specs/002-tuner-ux/spec.md`

## Summary

Añadir tres mejoras de experiencia de usuario al afinador cromático existente: (1) soporte de tema oscuro/claro/auto con preferencia persistida en DataStore, (2) mantener la pantalla encendida mientras el afinador está activo mediante `view.keepScreenOn`, y (3) feedback háptico de un pulso corto al entrar en el rango ±5 cents usando `VibrationEffect` (API 26+). Todo implementado en Kotlin/Jetpack Compose sin introducir nuevas dependencias de DI.

## Technical Context

**Language/Version**: Kotlin 1.9+ / JVM 11  
**Primary Dependencies**: Jetpack Compose (BOM actual), Material3, DataStore Preferences 1.1.x (nueva), AndroidX Lifecycle  
**Storage**: DataStore Preferences — una clave `theme_mode: String`  
**Testing**: JUnit4 (unit), Compose UI Test (instrumental)  
**Target Platform**: Android API 24+ (minSdk = 24, targetSdk = 36)  
**Project Type**: Mobile app — pantalla única + pantalla de ajustes, sin backend  
**Performance Goals**: Transición de tema < 1 frame (recomposición inmediata); pulso háptico < 200 ms tras cruzar ±5 cents  
**Constraints**: Sin Hilt; sin Jetpack Navigation (navegación por state simple); permiso `VIBRATE` (normal, no runtime); degradación silenciosa en API < 26 para háptico  
**Scale/Scope**: ~5 archivos nuevos/modificados; sin cambios en lógica de audio ni de detección de tono

## Constitution Check

La constitución está en formato de plantilla sin principios definidos. Se aplican las mismas buenas prácticas usadas en `001-chromatic-tuner`:

| Principio implícito | Estado |
|---------------------|--------|
| Separación: lógica de preferencias vs. UI | ✅ `UserPreferencesRepository` independiente de Compose |
| Permisos mínimos — solo se agrega `VIBRATE` (normal) | ✅ Sin permisos de runtime adicionales |
| Sin dependencias innecesarias — DataStore justificado por Flow nativo | ✅ Alternativa SharedPreferences descartada |
| Testabilidad de la lógica de transición (haptic edge detection) | ✅ Lógica pura en ViewModel, sin Android context |
| Degradación graceful en API < 26 | ✅ Guard explícito antes de VibrationEffect |

## Project Structure

### Documentation (this feature)

```text
specs/002-tuner-ux/
├── plan.md              # Este archivo
├── research.md          # Decisiones técnicas (Phase 0)
├── data-model.md        # Entidades y transiciones de estado
├── quickstart.md        # Guía de verificación manual
├── contracts/
│   └── ui-contracts.md  # Contratos de composables e interfaces
└── tasks.md             # Generado por /speckit-tasks
```

### Source Code

```text
app/src/main/java/com/mx/mondra/
├── settings/
│   ├── ThemeMode.kt                        # Enum: LIGHT, DARK, AUTO
│   └── UserPreferencesRepository.kt        # Interface + DataStore impl + Context extension
├── tuner/
│   └── ui/
│       ├── SettingsScreen.kt               # Composable: selector de tema + back
│       ├── TunerScreen.kt                  # [MOD] wake lock + haptic trigger + settings button
│       └── TunerViewModel.kt               # [MOD] hapticEvents SharedFlow + wasInTune tracking
├── ui/theme/
│   └── Theme.kt                            # [MOD] acepta ThemeMode en lugar de Boolean
└── MainActivity.kt                         # [MOD] observa themeMode, nav state, AppScreen

app/src/main/AndroidManifest.xml            # [MOD] agrega <uses-permission VIBRATE>
app/build.gradle.kts                        # [MOD] agrega datastore-preferences

app/src/test/java/com/mx/mondra/
└── settings/
    └── ThemeModeTest.kt                    # Unit: ThemeMode default, DataStore round-trip
app/src/test/java/com/mx/mondra/
└── tuner/ui/
    └── TunerViewModelHapticTest.kt         # Unit: edge detection (wasInTune transitions)

app/src/androidTest/java/com/mx/mondra/
└── tuner/ui/
    └── SettingsScreenTest.kt               # Compose UI: theme picker interactions
```

**Structure Decision**: Se extiende la estructura de módulo único existente. La carpeta `settings/` es nueva bajo el paquete raíz (no bajo `tuner/`) porque las preferencias de usuario son transversales a la app, no exclusivas del afinador.

## Complexity Tracking

No se registran violaciones a la constitución. No aplica.
