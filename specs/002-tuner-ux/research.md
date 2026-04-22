# Research: Chromatic Tuner UX Improvements

## Decision 1 — Theme Preference Persistence

**Decision**: Use Jetpack DataStore (Preferences DataStore) to persist the user's theme selection.

**Rationale**: The existing app already depends on AndroidX Lifecycle and Compose. DataStore is part of the same ecosystem, returns a Kotlin `Flow<Preferences>` natively, integrates cleanly with `collectAsState()` in Compose, and avoids the thread-safety issues of `SharedPreferences`. No Hilt is needed — a singleton instance via `Context.dataStore` delegate is sufficient.

**Alternatives considered**:
- `SharedPreferences` — synchronous reads, not Flow-native, officially soft-deprecated for new code.
- Room database — overkill for a single enum value.

**Dependency to add**: `androidx.datastore:datastore-preferences:1.1.x`

---

## Decision 2 — Theme Mode Propagation

**Decision**: Observe the `ThemeMode` preference as a `StateFlow` in `MainActivity` (via `collectAsStateWithLifecycle`) and pass the resolved `darkTheme: Boolean` down to `MondraTheme`.

**Rationale**: `MondraTheme` already accepts a `darkTheme` boolean. The cleanest change is to compute that boolean from `ThemeMode` (AUTO → `isSystemInDarkTheme()`, LIGHT → false, DARK → true) at the call site in `MainActivity`, avoiding changes deeper in the theme layer. A `SettingsViewModel` or a shared `AppViewModel` owned by `MainActivity` can hold the preference `StateFlow`.

**Alternatives considered**:
- `CompositionLocal` for ThemeMode — valid but adds indirection; direct parameter is simpler for a single-screen app.
- Separate SettingsViewModel — reasonable but the theme preference is needed at the root level anyway, so it lives in MainActivity's scope.

---

## Decision 3 — Navigation to Settings Screen

**Decision**: Implement navigation as a sealed `AppScreen` state held in a `MutableState<AppScreen>` in `MainActivity`'s `setContent` lambda. No Navigation Compose library is added.

**Rationale**: The app is a single-screen app with no existing navigation graph. Adding Jetpack Navigation Compose for one additional screen introduces significant boilerplate. A simple state-driven screen swap matches the existing DI pattern (no Hilt, no NavController) and is trivially reversible.

```
sealed class AppScreen { object Tuner : AppScreen(); object Settings : AppScreen() }
```

**Alternatives considered**:
- Jetpack Navigation Compose — correct for multi-screen apps but overkill for exactly two screens.
- BackHandler + Activity back-stack — fragile without a navigation stack manager.

---

## Decision 4 — Screen Wake Lock in Compose

**Decision**: Use `view.keepScreenOn = true/false` via `DisposableEffect` inside `TunerScreen`.

**Rationale**: `view.keepScreenOn` (backed by `FLAG_KEEP_SCREEN_ON`) is the simplest, non-deprecated approach that works across all supported API levels (24+). `DisposableEffect` fires when the composable enters/leaves the composition tree, which is exactly the desired lifecycle. No additional permissions are needed.

```kotlin
val view = LocalView.current
DisposableEffect(Unit) {
    view.keepScreenOn = true
    onDispose { view.keepScreenOn = false }
}
```

The effect is placed only inside `ListeningContent` (or the `TunerScreen` root when state is `Listening`), so the lock is naturally released when the user leaves the tuner screen.

**Alternatives considered**:
- `PowerManager.WakeLock` — requires `WAKE_LOCK` permission and explicit acquire/release; more complex lifecycle management; `keepScreenOn` is sufficient and permission-free.
- `FLAG_KEEP_SCREEN_ON` via `window.addFlags()` in the Activity — works but requires Activity context in the composable; `LocalView` is cleaner.

---

## Decision 5 — Haptic Feedback Implementation

**Decision**: Use `VibrationEffect.createOneShot(50L, VibrationEffect.DEFAULT_AMPLITUDE)` for API 26+, accessed via `getSystemService(Context.VIBRATOR_SERVICE)`. Gracefully degrade to no-op on unsupported devices or API < 26.

**Rationale**: `VibrationEffect` was introduced in API 26 and is the modern API. A 50 ms pulse at default amplitude is the standard "light tap" pattern on Android. `VibrationEffect.EFFECT_CLICK` (a predefined haptic constant from API 29) could also be used but requires API 29; the `createOneShot` approach covers the full API 26–36 range.

**No permission needed**: `VIBRATE` permission is required, but it is a normal (not dangerous) permission — no runtime request needed, just a manifest declaration.

**Alternatives considered**:
- `HapticFeedbackConstants` via `view.performHapticFeedback()` — simpler API, but no control over intensity or duration; limited to predefined constants; not as reliable cross-device.
- `VibrationEffect.EFFECT_CLICK` — cleaner semantics but requires API 29.

---

## Decision 6 — Haptic Edge Detection (In-Tune Transition)

**Decision**: Track a `wasInTune: Boolean` flag in `TunerViewModel`. On each new `PitchReading`, compute `isInTune = abs(cents) <= 5f`. When `!wasInTune && isInTune`, emit a unit event via a `MutableSharedFlow<Unit>(extraBufferCapacity = 1)`. `TunerScreen` observes this flow and triggers the haptic.

**Rationale**: The event-based `SharedFlow` approach keeps the ViewModel free of Android platform imports (the vibrator is accessed only in the Composable/Activity layer), maintaining testability of the domain logic. `extraBufferCapacity = 1` prevents suspending the audio processing coroutine if the UI hasn't consumed the last event yet.

**Alternatives considered**:
- Tracking `isInTune` as part of `TunerState` — simpler, but leads to the composable polling state rather than reacting to events; risks duplicate haptic triggers on recomposition.
- Calling the vibrator from the ViewModel — couples the ViewModel to Android context, reduces testability.
