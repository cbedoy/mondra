# UI Contracts: Chromatic Tuner UX Improvements

Public composable and repository interfaces that cross module/layer boundaries.

---

## MondraTheme (updated)

```kotlin
@Composable
fun MondraTheme(
    themeMode: ThemeMode = ThemeMode.AUTO,   // NEW: replaces hardcoded isSystemInDarkTheme()
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
)
```

**Behavior**:
- `AUTO` → resolves `darkTheme` from `isSystemInDarkTheme()` inside the composable
- `LIGHT` → `darkTheme = false`
- `DARK` → `darkTheme = true`

**Breaking change from v1**: The `darkTheme: Boolean` parameter is replaced by `themeMode: ThemeMode`. Only `MainActivity` calls `MondraTheme`, so the impact is localized.

---

## TunerScreen (updated)

```kotlin
@Composable
fun TunerScreen(
    state: TunerState,
    onOpenSettings: () -> Unit,
    hapticEvents: Flow<Unit>,               // NEW: consumed to trigger haptic pulse
    modifier: Modifier = Modifier
)
```

**Responsibilities**:
- Renders tuner state (unchanged)
- Displays a Settings button visible in all states (navigates to SettingsScreen)
- Activates screen wake lock via `DisposableEffect` when in `TunerState.Listening`
- Collects `hapticEvents` and fires one haptic pulse per emission

---

## SettingsScreen (new)

```kotlin
@Composable
fun SettingsScreen(
    currentTheme: ThemeMode,
    onThemeSelected: (ThemeMode) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
)
```

**Behavior**:
- Displays three selectable options: Auto, Light, Dark
- Calls `onThemeSelected` immediately on tap (no confirm button)
- `onBack` maps to the system back gesture and a visible back button

---

## UserPreferencesRepository (new)

```kotlin
interface UserPreferencesRepository {
    val themeMode: Flow<ThemeMode>
    suspend fun setThemeMode(mode: ThemeMode)
}
```

**Implementation**: `DataStoreUserPreferencesRepository` reads/writes `ThemeMode` from Preferences DataStore. Provided as a singleton via a top-level `val Context.userPreferencesRepository` extension (no Hilt).

---

## TunerViewModel (updated — new output)

```kotlin
val hapticEvents: SharedFlow<Unit>   // NEW: emits Unit on each in-tune transition entry
```

Existing `state: StateFlow<TunerState>` is unchanged.
