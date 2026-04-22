# Tasks: Chromatic Tuner UX Improvements

**Input**: Design documents from `specs/002-tuner-ux/`
**Prerequisites**: plan.md ✅, spec.md ✅, research.md ✅, data-model.md ✅, contracts/ ✅, quickstart.md ✅

**Organization**: Tasks grouped by user story for independent implementation and delivery.

## Format: `[ID] [P?] [Story] Description`

- **[P]**: Can run in parallel (different files, no dependencies on incomplete tasks)
- **[Story]**: Which user story this task belongs to (US1 = Theme, US2 = Wake Lock, US3 = Haptic)

---

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: Add new dependency and permission before any feature code is written.

- [x] T001 [P] Add `androidx.datastore:datastore-preferences:1.1.1` to `app/build.gradle.kts` (implementation block)
- [x] T002 [P] Add `<uses-permission android:name="android.permission.VIBRATE" />` to `app/src/main/AndroidManifest.xml`

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: Core types and updated theme composable that all three user stories depend on.

**⚠️ CRITICAL**: No user story work can begin until this phase is complete.

- [x] T003 Create `ThemeMode.kt` enum with three values (`LIGHT`, `DARK`, `AUTO`) and a `companion object { val DEFAULT = AUTO }` in `app/src/main/java/com/mx/mondra/settings/ThemeMode.kt`
- [x] T004 Create `UserPreferencesRepository.kt` in `app/src/main/java/com/mx/mondra/settings/UserPreferencesRepository.kt` with: (a) `interface UserPreferencesRepository { val themeMode: Flow<ThemeMode>; suspend fun setThemeMode(mode: ThemeMode) }`, (b) `DataStoreUserPreferencesRepository` implementation using a `"theme_mode"` string preference key and `ThemeMode.AUTO` as the default, (c) a `val Context.userPreferencesRepository: UserPreferencesRepository` singleton extension backed by a lazy DataStore delegate
- [x] T005 [P] Update `MondraTheme` in `app/src/main/java/com/mx/mondra/ui/theme/Theme.kt` to replace the `darkTheme: Boolean` parameter with `themeMode: ThemeMode = ThemeMode.AUTO`; compute `val darkTheme = when (themeMode) { DARK -> true; LIGHT -> false; AUTO -> isSystemInDarkTheme() }` and keep the rest of the function unchanged

**Note**: T004 depends on T003. T005 depends on T003. T004 and T005 can run in parallel once T003 is complete.

**Checkpoint**: Foundation ready — `ThemeMode`, `UserPreferencesRepository`, and updated `MondraTheme` exist and compile.

---

## Phase 3: User Story 1 — Manual Theme Selection (Priority: P1) 🎯 MVP

**Goal**: User can choose Light / Dark / Auto theme in Settings; choice persists across restarts and applies in real time.

**Independent Test**: Open Settings → select Dark → app switches immediately. Kill and reopen → still Dark. Select Auto → system dark mode toggle changes app theme in real time.

- [x] T006 [P] [US1] Create `SettingsScreen.kt` in `app/src/main/java/com/mx/mondra/tuner/ui/SettingsScreen.kt` — a `@Composable fun SettingsScreen(currentTheme: ThemeMode, onThemeSelected: (ThemeMode) -> Unit, onBack: () -> Unit, modifier: Modifier = Modifier)` that displays a back button and three selectable rows (Auto, Light, Dark), calling `onThemeSelected` immediately on tap with no confirmation step
- [x] T007 [US1] Update `MainActivity.kt` to: (a) define `sealed class AppScreen { object Tuner : AppScreen(); object Settings : AppScreen() }`, (b) add `var currentScreen by remember { mutableStateOf<AppScreen>(AppScreen.Tuner) }` inside `setContent`, (c) observe `applicationContext.userPreferencesRepository.themeMode.collectAsStateWithLifecycle(ThemeMode.AUTO)` and pass it to `MondraTheme(themeMode = ...)`, (d) render `TunerScreen` or `SettingsScreen` based on `currentScreen`, wiring `onNavigateToSettings = { currentScreen = AppScreen.Settings }`, `onThemeSelected = { ... repo.setThemeMode(it) }`, and `onBack = { currentScreen = AppScreen.Tuner }` — wrap repo writes in `lifecycleScope.launch`
- [x] T008 [US1] Update `TunerScreen.kt` in `app/src/main/java/com/mx/mondra/tuner/ui/TunerScreen.kt` to add an `onNavigateToSettings: () -> Unit` parameter and render a settings `IconButton` (gear icon) visible in all states, placed in a `Box` overlay at `Alignment.TopEnd` with 16 dp padding — call `onNavigateToSettings` on tap

**Checkpoint**: Theme selection fully functional. App compiles and runs. All three acceptance scenarios in the spec are verifiable manually.

---

## Phase 4: User Story 2 — Screen Stays On While Tuning (Priority: P2)

**Goal**: Display stays on for the entire tuning session without user touching the screen.

**Independent Test**: Open tuner, idle for 2× the device's screen timeout duration — screen must stay on. Navigate away → normal timeout resumes within one timeout cycle.

- [x] T009 [US2] Update `TunerScreen.kt` in `app/src/main/java/com/mx/mondra/tuner/ui/TunerScreen.kt` inside the `ListeningContent` composable: add `val view = LocalView.current` and a `DisposableEffect(Unit) { view.keepScreenOn = true; onDispose { view.keepScreenOn = false } }` — this ensures the flag is set exactly when the listening UI is on screen and cleared on any navigation away or composition disposal

**Checkpoint**: Wake lock active while tuner is visible. Device screen does not dim or lock during a tuning session. Verified against quickstart.md wake lock test.

---

## Phase 5: User Story 3 — Haptic Feedback When In Tune (Priority: P3)

**Goal**: A single short vibration fires the moment pitch enters the ±5 cent in-tune zone; does not repeat while pitch stays in zone.

**Independent Test**: Play a note, tune it to within ±5 cents — one vibration fires. Sustain the in-tune pitch — no further vibrations. Detune and retune — one vibration fires again per entry.

- [x] T010 [US3] Update `TunerViewModel.kt` in `app/src/main/java/com/mx/mondra/tuner/ui/TunerViewModel.kt`: (a) add `private var wasInTune = false` field, (b) add `private val _hapticEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)` and expose it as `val hapticEvents: SharedFlow<Unit> = _hapticEvents`, (c) inside the `collect` block after computing `_state.value`, add edge detection: `val isInTune = reading != null && kotlin.math.abs(reading.cents) <= 5f; if (!wasInTune && isInTune) _hapticEvents.tryEmit(Unit); wasInTune = isInTune`
- [x] T011 [US3] Update `TunerScreen.kt` in `app/src/main/java/com/mx/mondra/tuner/ui/TunerScreen.kt`: (a) add `hapticEvents: Flow<Unit>` parameter to `TunerScreen`, (b) add a `val context = LocalContext.current` inside the composable, (c) add `LaunchedEffect(hapticEvents) { hapticEvents.collect { if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) { val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator; vibrator?.vibrate(VibrationEffect.createOneShot(50L, VibrationEffect.DEFAULT_AMPLITUDE)) } } }`
- [x] T012 [US3] Update `MainActivity.kt` to pass `hapticEvents = tunerViewModel.hapticEvents` to the `TunerScreen` call — this is the only change needed; `TunerViewModel` is already instantiated via `viewModel()`

**Checkpoint**: Haptic fires once per in-tune entry. Verified against quickstart.md haptic test. Graceful degradation confirmed on emulator (API < 26 produces no crash).

---

## Phase 6: Polish & Cross-Cutting Concerns

**Purpose**: Unit tests for the two new testable units, and final manual validation.

- [x] T013 [P] Write `ThemeModeTest.kt` in `app/src/test/java/com/mx/mondra/settings/ThemeModeTest.kt` — verify: `ThemeMode.DEFAULT == ThemeMode.AUTO`, all three enum values exist, no unexpected values
- [x] T014 [P] Write `TunerViewModelHapticTest.kt` in `app/src/test/java/com/mx/mondra/tuner/ui/TunerViewModelHapticTest.kt` — use `Turbine` or manual `SharedFlow` collection to verify: (a) entering in-tune zone emits exactly one event, (b) staying in-tune emits no further events, (c) exiting and re-entering emits exactly one more event
- [x] T015 Run the manual validation checklist in `specs/002-tuner-ux/quickstart.md` for all three features on a physical device or API 26+ emulator

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: No dependencies — start immediately, T001 and T002 in parallel
- **Foundational (Phase 2)**: Depends on Phase 1 completion — T003 first, then T004 and T005 in parallel
- **US1 (Phase 3)**: Depends on Phase 2 — T006 and T007 in parallel, then T008
- **US2 (Phase 4)**: Depends on Phase 2 — T009 after T008 (same file: TunerScreen.kt)
- **US3 (Phase 5)**: Depends on Phase 2 — T010 first, then T011 (after T009, same file), then T012 (after T007, same file)
- **Polish (Phase 6)**: Depends on all story phases — T013 and T014 in parallel, then T015

### User Story Dependencies

- **US1 (P1)**: Only depends on Foundational — no dependency on US2 or US3
- **US2 (P2)**: Only depends on Foundational + T008 being complete (shared TunerScreen.kt)
- **US3 (P3)**: Only depends on Foundational + T009 being complete (shared TunerScreen.kt) + T007 complete (shared MainActivity.kt)

### Files Modified Per Task (conflict map)

| File | Tasks |
|------|-------|
| `app/build.gradle.kts` | T001 |
| `AndroidManifest.xml` | T002 |
| `settings/ThemeMode.kt` | T003 (new) |
| `settings/UserPreferencesRepository.kt` | T004 (new) |
| `ui/theme/Theme.kt` | T005 |
| `tuner/ui/SettingsScreen.kt` | T006 (new) |
| `MainActivity.kt` | T007, T012 (sequential) |
| `tuner/ui/TunerScreen.kt` | T008, T009, T011 (sequential) |
| `tuner/ui/TunerViewModel.kt` | T010 |

---

## Parallel Example: Phase 2 (Foundational)

```
# After T003 completes:
Task T004: "Create UserPreferencesRepository in .../settings/UserPreferencesRepository.kt"
Task T005: "Update MondraTheme signature in .../ui/theme/Theme.kt"
# Both touch different files → run in parallel
```

## Parallel Example: Phase 3 (US1)

```
# After Foundational phase completes:
Task T006: "Create SettingsScreen.kt"
Task T007: "Update MainActivity.kt for theme + navigation"
# Both touch different files → run in parallel
# T008 waits for T006 and T007 before modifying TunerScreen.kt
```

---

## Implementation Strategy

### MVP (User Story 1 — Theme Selection)

1. Complete Phase 1: Setup (T001, T002)
2. Complete Phase 2: Foundational (T003 → T004 + T005)
3. Complete Phase 3: US1 (T006 + T007 → T008)
4. **STOP and VALIDATE**: Theme switch, persistence, auto mode
5. Ship as a standalone UX improvement if needed

### Incremental Delivery

1. Phase 1 + 2 + 3 → Theme selection working → Demo/Ship
2. Add Phase 4 → Wake lock working → Demo/Ship
3. Add Phase 5 → Haptic feedback working → Demo/Ship
4. Phase 6 → Tests + final validation

---

## Notes

- `TunerScreen.kt` is modified in T008, T009, and T011 — these MUST be sequential to avoid conflicts
- `MainActivity.kt` is modified in T007 and T012 — T012 must follow T007
- `[P]` tasks touch different files and have no incomplete dependencies
- Each story checkpoint maps directly to the `quickstart.md` manual test steps
- No new Hilt or navigation library is introduced — keep it consistent with the existing DI pattern
