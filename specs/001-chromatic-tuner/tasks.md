# Tasks: Afinador Cromático

**Input**: Design documents from `/specs/001-chromatic-tuner/`
**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/ui-contracts.md

**Organization**: Tareas agrupadas por user story para implementación y prueba independiente de cada historia.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Puede ejecutarse en paralelo (archivos distintos, sin dependencias incompletas)
- **[Story]**: A qué user story pertenece la tarea (US1, US2, US3)

---

## Phase 1: Setup (Infraestructura compartida)

**Purpose**: Preparar el proyecto con dependencias y permisos necesarios antes de cualquier implementación.

- [ ] T001 Agregar dependencias de ViewModel, Lifecycle y Coroutines en `app/build.gradle.kts`
- [ ] T002 Agregar permiso `RECORD_AUDIO` en `app/src/main/AndroidManifest.xml`
- [ ] T003 [P] Crear estructura de paquetes bajo `app/src/main/java/com/mx/mondra/tuner/` (domain/, audio/, ui/, di/)

---

## Phase 2: Foundational (Prerrequisitos bloqueantes)

**Purpose**: Modelos de datos compartidos por todas las user stories. Deben completarse antes de cualquier historia.

**⚠️ CRÍTICO**: Ninguna user story puede comenzar hasta completar esta fase.

- [ ] T004 Crear data classes `PitchReading` y sealed class `TunerState` en `app/src/main/java/com/mx/mondra/tuner/domain/TunerModels.kt`

**Checkpoint**: Modelos listos — las user stories pueden comenzar.

---

## Phase 3: User Story 1 — Detección de nota en tiempo real (Priority: P1) 🎯 MVP

**Goal**: El músico abre la app, concede permiso y ve nota, Hz y cents actualizándose en tiempo real.

**Independent Test**: Ejecutar `./gradlew test` para dominio puro; instalar la app, tocar La 440 Hz y verificar que muestra "A4 | 440.0 Hz | 0 cents".

### Tests de dominio para US1

- [ ] T005 [P] [US1] Escribir tests unitarios para `PitchDetector` en `app/src/test/java/com/mx/mondra/tuner/domain/PitchDetectorTest.kt`
- [ ] T006 [P] [US1] Escribir tests unitarios para `NoteResolver` en `app/src/test/java/com/mx/mondra/tuner/domain/NoteResolverTest.kt`

### Implementación de US1

- [ ] T007 [P] [US1] Implementar algoritmo YIN en `app/src/main/java/com/mx/mondra/tuner/domain/PitchDetector.kt` (depende de T004)
- [ ] T008 [P] [US1] Implementar cálculo de nota y cents en `app/src/main/java/com/mx/mondra/tuner/domain/NoteResolver.kt` (depende de T004)
- [ ] T009 [US1] Implementar `AudioCaptureManager` con `AudioRecord` y `Flow<ShortArray>` en `app/src/main/java/com/mx/mondra/tuner/audio/AudioCaptureManager.kt` (depende de T007, T008)
- [ ] T010 [US1] Implementar `TunerViewModel` conectando pipeline de audio con `StateFlow<TunerState>` en `app/src/main/java/com/mx/mondra/tuner/ui/TunerViewModel.kt` (depende de T009)
- [ ] T011 [US1] Implementar `TunerScreen` composable mostrando nombre de nota, Hz y cents como texto en `app/src/main/java/com/mx/mondra/tuner/ui/TunerScreen.kt` (depende de T010)

**Checkpoint**: US1 funcional — tocar una nota muestra datos de afinación en pantalla.

---

## Phase 4: User Story 2 — Indicador visual de afinación (Priority: P2)

**Goal**: El músico ve una aguja animada que se desplaza según la desviación en cents, con colores verde/amarillo/rojo.

**Independent Test**: Con la app instalada, tocar una nota y verificar que la aguja se centra en verde (afinado) o se desplaza con color (desafinado).

### Implementación de US2

- [ ] T012 [P] [US2] Implementar `TunerNeedle` composable con `Canvas` y `Animatable<Float>` en `app/src/main/java/com/mx/mondra/tuner/ui/TunerNeedle.kt` (depende de T004)
- [ ] T013 [US2] Integrar `TunerNeedle` dentro de `TunerScreen` reemplazando o complementando el display de cents en `app/src/main/java/com/mx/mondra/tuner/ui/TunerScreen.kt` (depende de T011, T012)

**Checkpoint**: US2 funcional — aguja animada visible con color según desviación.

---

## Phase 5: User Story 3 — Flujo de permiso de micrófono (Priority: P3)

**Goal**: La app solicita permiso al primer uso, inicia detección automáticamente si fue concedido, y muestra estado explicativo con enlace a ajustes si fue denegado.

**Independent Test**: Instalar la app en dispositivo limpio y verificar los tres escenarios: primer uso, permiso concedido, permiso denegado.

### Implementación de US3

- [ ] T014 [US3] Implementar solicitud de permiso `RECORD_AUDIO` con `ActivityResultContracts.RequestPermission` en `app/src/main/java/com/mx/mondra/MainActivity.kt` (depende de T011)
- [ ] T015 [US3] Agregar renderizado de estados `NoPermission` y `Error` a `TunerScreen` con botón de enlace a `Settings.ACTION_APPLICATION_DETAILS_SETTINGS` en `app/src/main/java/com/mx/mondra/tuner/ui/TunerScreen.kt` (depende de T014)

**Checkpoint**: US3 funcional — flujo completo de permisos desde instalación limpia.

---

## Phase 6: Polish & Cross-Cutting Concerns

**Purpose**: DI, validación final y limpieza.

- [ ] T016 [P] Crear fábrica manual `TunerModule` para instanciar `AudioCaptureManager` y `TunerViewModel` en `app/src/main/java/com/mx/mondra/tuner/di/TunerModule.kt`
- [ ] T017 Ejecutar `./gradlew test` y verificar que todos los tests unitarios pasan
- [ ] T018 Ejecutar `./gradlew installDebug` y validar los escenarios del `quickstart.md` manualmente

---

## Dependencies & Execution Order

### Dependencias de fase

- **Setup (Phase 1)**: Sin dependencias — puede comenzar de inmediato
- **Foundational (Phase 2)**: Depende de Phase 1 — **bloquea todas las user stories**
- **User Stories (Phase 3–5)**: Todas dependen de Phase 2
  - US1 (P1) → US2 (P2) → US3 (P3) en orden de prioridad
  - US2 y US3 pueden comenzar en paralelo si US1 está completa
- **Polish (Phase 6)**: Depende de US1–US3 completas

### Dependencias entre user stories

- **US1 (P1)**: Sin dependencias externas — MVP independiente
- **US2 (P2)**: Depende de US1 (necesita `TunerScreen` para integrar la aguja)
- **US3 (P3)**: Depende de US1 (necesita `TunerScreen` para los estados de permiso)

### Dentro de cada user story

- Tests de dominio (T005, T006) → antes de implementación de dominio (T007, T008)
- Dominio (T007, T008) → AudioCaptureManager (T009) → ViewModel (T010) → UI (T011)
- Modelo de aguja (T012) puede desarrollarse en paralelo con el resto de US1

### Oportunidades de paralelismo

- T001, T002, T003 en Phase 1 son independientes entre sí
- T005 y T006 (tests) pueden escribirse en paralelo
- T007 y T008 (dominio) pueden implementarse en paralelo
- T012 (TunerNeedle) puede implementarse en paralelo durante US1

---

## Parallel Example: User Story 1

```bash
# Tests de dominio en paralelo:
Task: "PitchDetectorTest en app/src/test/.../PitchDetectorTest.kt"
Task: "NoteResolverTest en app/src/test/.../NoteResolverTest.kt"

# Implementación de dominio en paralelo (tras tests):
Task: "PitchDetector.kt — algoritmo YIN"
Task: "NoteResolver.kt — cálculo de nota y cents"
```

---

## Implementation Strategy

### MVP First (User Story 1 únicamente)

1. Completar Phase 1: Setup
2. Completar Phase 2: Foundational (**CRÍTICO**)
3. Completar Phase 3: User Story 1
4. **PARAR Y VALIDAR**: `./gradlew test` + instalar app + tocar La 440 Hz
5. Demo funcional con texto de nota, Hz y cents

### Entrega incremental

1. Setup + Foundational → base lista
2. US1 → app funcional con texto → **MVP demostrable**
3. US2 → aguja animada → experiencia visual completa
4. US3 → flujo de permisos → app lista para producción
5. Polish → calidad de código y validación final

---

## Notes

- `[P]` = archivos distintos, sin dependencias incompletas
- `[Story]` mapea la tarea a su user story para trazabilidad
- Los tests de dominio (T005, T006) deben **fallar** antes de implementar T007, T008
- Hacer commit después de cada checkpoint
- `PitchDetector` y `NoteResolver` son Kotlin puro (sin Android SDK) — testeables con JUnit sin emulador
- `AudioCaptureManager` requiere dispositivo físico o emulador para prueba real