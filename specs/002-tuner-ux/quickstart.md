# Quickstart: Chromatic Tuner UX Improvements

## Prerequisites

- Android Studio Hedgehog or later
- Device / emulator running API 24+ (haptic feedback requires API 26+)
- Existing Mondra project builds successfully on `main`

## New Dependency

Add to `app/build.gradle.kts`:

```kotlin
implementation("androidx.datastore:datastore-preferences:1.1.1")
```

## New Permission

Add to `app/src/main/AndroidManifest.xml`:

```xml
<uses-permission android:name="android.permission.VIBRATE" />
```

## Feature Entry Points

| Feature | Where to find it |
|---------|-----------------|
| Theme selection | Launch app → tap Settings icon → "Tema" group |
| Screen wake lock | Automatic while TunerScreen is visible |
| Haptic feedback | Play a note within ±5 cents of target pitch |

## Testing Each Feature

### Theme
1. Open Settings → select Dark → app switches immediately
2. Kill and reopen the app → Dark theme persists
3. Select Auto → change system theme (Settings → Display → Dark Mode) → app follows

### Wake Lock
1. Set device screen timeout to 15 seconds
2. Open tuner, do NOT touch the screen
3. After 30+ seconds the screen must still be on
4. Navigate to Settings screen — screen timeout resumes within 15 s

### Haptic
1. Play any note on an instrument
2. Tune it to the reference pitch until the cents readout is between −5 and +5
3. A single short vibration fires as the needle crosses into the green zone
4. Staying in tune produces no further vibrations until you detune and retune

## Key Files (after implementation)

```
app/src/main/java/com/mx/mondra/
├── settings/
│   ├── ThemeMode.kt
│   └── UserPreferencesRepository.kt
├── tuner/
│   └── ui/
│       ├── SettingsScreen.kt
│       ├── TunerScreen.kt          (updated)
│       └── TunerViewModel.kt       (updated)
├── ui/theme/
│   └── Theme.kt                    (updated)
└── MainActivity.kt                 (updated)
```
