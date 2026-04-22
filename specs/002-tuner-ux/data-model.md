# Data Model: Chromatic Tuner UX Improvements

## Entities

### ThemeMode (new)

Represents the user's chosen display mode.

| Field | Type | Values | Notes |
|-------|------|--------|-------|
| — | enum | `LIGHT`, `DARK`, `AUTO` | Persisted via DataStore |

- `AUTO`: resolves to dark/light at runtime based on the system preference.
- Default value: `AUTO`.

---

### UserPreferences (new)

A value object holding all persisted user settings. Intentionally kept flat — no nested objects — to match DataStore's key-value model.

| Field | Type | Default | Validation |
|-------|------|---------|------------|
| `themeMode` | `ThemeMode` | `AUTO` | Must be one of the three enum values |

**Persistence key**: `"theme_mode"` (string key in DataStore Preferences).

---

### TunerState (updated — no schema change)

Existing sealed class. No new fields added. The `inTune` transition is derived at the ViewModel layer from `PitchReading.cents`, not stored in the state.

---

### HapticEvent (new — ephemeral, not persisted)

Represents the moment when pitch deviation crosses into the in-tune zone (≤ ±5 cents). Carried as `Unit` in a `SharedFlow`; there is no payload — the event itself is the signal.

---

## State Transitions

### Theme preference lifecycle

```
[First launch]
    → ThemeMode.AUTO (default read from DataStore)
    → Rendered with isSystemInDarkTheme()

[User opens Settings → selects DARK]
    → DataStore.edit { prefs[THEME_KEY] = "DARK" }
    → MainActivity StateFlow emits ThemeMode.DARK
    → MondraTheme(darkTheme = true) recomposed immediately

[User selects LIGHT]
    → Same flow, darkTheme = false

[User selects AUTO]
    → darkTheme = isSystemInDarkTheme() (re-evaluated each recomposition)
```

### Screen wake lock lifecycle

```
[TunerScreen enters composition]
    → DisposableEffect fires: view.keepScreenOn = true

[User navigates to SettingsScreen]
    → TunerScreen leaves composition
    → DisposableEffect onDispose fires: view.keepScreenOn = false

[App backgrounded]
    → Activity onStop, composable not visible
    → view.keepScreenOn = false automatically (FLAG cleared by system on window hide)
```

### Haptic feedback state machine

```
State: wasInTune (Boolean), starts as false

On each PitchReading:
    isInTune = abs(reading.cents) <= 5f

    if (!wasInTune && isInTune):
        hapticEvents.tryEmit(Unit)   // fire once on entry
    
    wasInTune = isInTune

// wasInTune resets to false when reading becomes null (no signal detected)
```

---

## Persistence Schema

**DataStore file**: `user_preferences.preferences_pb` (auto-named by DataStore)

| Key | Type | Default | Possible values |
|-----|------|---------|-----------------|
| `theme_mode` | String | `"AUTO"` | `"LIGHT"`, `"DARK"`, `"AUTO"` |

No migration needed — first read returns the default when key is absent.