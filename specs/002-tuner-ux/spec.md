# Feature Specification: Chromatic Tuner UX Improvements

**Feature Branch**: `002-tuner-ux`  
**Created**: 2026-04-22  
**Status**: Draft  
**Input**: User description: "Mejoras de experiencia de usuario para el afinador cromático. 1) Tema oscuro/claro: soporte para seguir el tema del sistema (auto) con opción manual en settings. 2) Mantener pantalla encendida: activar FLAG_KEEP_SCREEN_ON mientras el afinador está activo, desactivarlo al salir. 3) Feedback háptico: vibración suave cuando la desviación entra en rango ±5 cents (afinado), usando VibrationEffect para API 26+. Todo en Kotlin/Jetpack Compose, Android nativo."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Manual Theme Selection (Priority: P1)

A musician opens the app in a dimly lit environment (rehearsal room, stage) and wants to switch to dark theme for eye comfort, regardless of the phone's current system theme. They navigate to Settings, select dark theme, and the entire app immediately adopts the dark color scheme. On their next session, the app remembers the choice.

**Why this priority**: Theme directly affects usability in common musician environments. It is the most visible UX improvement and sets the baseline for all subsequent visual work.

**Independent Test**: Can be fully tested by opening Settings, toggling the theme, and verifying the app reapplies the chosen theme on relaunch — delivers improved visual comfort independently.

**Acceptance Scenarios**:

1. **Given** the app is open and the system theme is light, **When** the user navigates to Settings and selects "Dark", **Then** the entire app switches to a dark color scheme immediately without restarting.
2. **Given** the user has manually selected "Dark" theme, **When** the app is closed and reopened, **Then** the dark theme is still active regardless of any system-level changes.
3. **Given** the user has selected "Auto" mode, **When** the system theme changes from light to dark, **Then** the app adapts its theme automatically in real time.
4. **Given** any theme is active, **When** the user switches theme in Settings, **Then** no content is lost or the screen does not flash unexpectedly.

---

### User Story 2 - Screen Stays On While Tuning (Priority: P2)

A guitarist has their phone propped on a music stand and is tuning one string at a time. Without touching the screen between strings, the phone would normally auto-lock and dim. With this feature, the screen stays active for as long as the tuner screen is open, turning off naturally only after the user leaves the tuner.

**Why this priority**: Screen lock during active tuning breaks the workflow and is a significant frustration. This is a targeted, high-impact UX fix that requires no user interaction once enabled.

**Independent Test**: Can be fully tested by opening the tuner screen, leaving the phone idle for longer than the system screen timeout, and confirming the display stays on — the tuner remains usable without touching the screen.

**Acceptance Scenarios**:

1. **Given** the tuner screen is open and the device screen timeout is set to 30 seconds, **When** the user does not touch the screen for 60 seconds, **Then** the screen remains on and the tuner is still active.
2. **Given** the tuner screen is open and the screen is kept awake, **When** the user navigates away from the tuner screen, **Then** the screen-always-on behavior is deactivated and normal device timeout resumes.
3. **Given** the app is backgrounded while the tuner is open, **When** the app returns to foreground on the tuner screen, **Then** the screen-always-on behavior is restored.

---

### User Story 3 - Haptic Feedback When In Tune (Priority: P3)

A bassist is tuning by ear in a loud environment and cannot easily monitor the screen continuously. When they land within ±5 cents of the target pitch, the phone gives a brief, gentle vibration — confirming the string is in tune without requiring them to look at the display.

**Why this priority**: Haptic feedback enhances the tuner's utility in noisy, hands-busy scenarios. It is additive and does not affect the core tuning experience if absent, making it lower priority than the theme and screen-wake features.

**Independent Test**: Can be fully tested by playing a note very close to a reference pitch and verifying the device vibrates once within ±5 cents — delivers confirmatory feedback independently.

**Acceptance Scenarios**:

1. **Given** the tuner is actively listening and the detected pitch deviation is greater than ±5 cents, **When** the pitch moves to within ±5 cents of the target, **Then** the device produces a single short, gentle vibration.
2. **Given** the pitch is already within ±5 cents and stays there, **When** the pitch does not exit and re-enter the ±5 cents range, **Then** the device does NOT vibrate repeatedly (no vibration spam).
3. **Given** the pitch briefly enters and then exits ±5 cents multiple times, **When** each crossing into the ±5 cent range occurs, **Then** exactly one vibration fires per entry event.
4. **Given** a device that does not support vibration, **When** the tuner detects an in-tune state, **Then** no vibration occurs and no error is shown — the feature degrades gracefully.

---

### Edge Cases

- What happens when the user has vibration muted at the system level? The haptic feedback is silently skipped; no fallback or warning is shown.
- What happens if the user toggles theme rapidly? The app applies the last selected value; intermediate states do not cause crashes or visual artifacts.
- What happens when the tuner is opened on a device running API < 26? Screen-always-on still works; haptic feedback uses a compatible fallback or is gracefully skipped.
- What happens when the app is in the background and the screen-wake lock is held? The lock is released as soon as the tuner is no longer in the foreground.
- What happens when "Auto" theme is selected and the device does not support dynamic theme switching? The app defaults to the light theme.

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: The app MUST offer three theme options in Settings: "Light", "Dark", and "Auto (follow system)".
- **FR-002**: The selected theme MUST be persisted and applied on every subsequent app launch until the user changes it.
- **FR-003**: In "Auto" mode, the app MUST update its theme in real time when the device system theme changes, without requiring a restart.
- **FR-004**: The tuner screen MUST prevent the device display from turning off or dimming while it is the active screen in the foreground.
- **FR-005**: The screen-always-on behavior MUST be deactivated immediately when the user navigates away from the tuner screen or backgrounds the app.
- **FR-006**: The app MUST produce a single short haptic vibration the moment the detected pitch deviation enters the ±5 cents range from outside that range.
- **FR-007**: Haptic feedback MUST NOT fire repeatedly while the pitch remains within ±5 cents; it fires once per entry into the in-tune zone.
- **FR-008**: Haptic feedback MUST degrade gracefully on devices without a vibrator or on API levels below 26, producing no errors and no user-visible failures.
- **FR-009**: Theme selection MUST be accessible from a Settings screen reachable from the tuner's main UI.
- **FR-010**: All three features MUST function correctly across the light, dark, and auto theme modes without visual regressions.

### Key Entities

- **Theme Preference**: The user's chosen display mode (Light / Dark / Auto). Persists across sessions.
- **Screen Wake Lock**: A system-level signal that keeps the display on while the tuner is active. Acquired on tuner entry, released on tuner exit.
- **In-Tune Event**: A discrete event fired when pitch deviation transitions from outside ±5 cents to within ±5 cents. Triggers one haptic pulse.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Users can change the app theme in Settings in under 5 seconds, and the change is visible immediately without restarting the app.
- **SC-002**: The screen remains on for the entire duration of an active tuning session (tested at 2× the device's default screen timeout) with no manual interaction.
- **SC-003**: A single haptic pulse is detected within 200 ms of the pitch entering the ±5 cent in-tune zone.
- **SC-004**: Haptic feedback fires no more than once per entry into the in-tune zone, verified across 10 consecutive enter/exit cycles.
- **SC-005**: On devices without vibration support or below the minimum API level, the app completes a full tuning session without errors or crashes related to haptic feedback.
- **SC-006**: The selected theme is correctly restored on 100% of app relaunches in a set of 5 consecutive close/reopen tests.

## Assumptions

- The target minimum Android API level for the project is already established; haptic feedback using the modern vibration API is available on API 26 and above, and the app already handles devices below that threshold elsewhere.
- "Auto" theme mode relies on the host device reporting a system-level dark/light preference; devices that do not expose this preference default to light theme.
- The Settings screen for theme selection is a new or existing screen within the current app navigation structure; a full Settings redesign is out of scope.
- Screen-always-on applies only to the chromatic tuner screen, not the entire app.
- Haptic feedback intensity is a single fixed "light" pulse; user-adjustable intensity is out of scope for this feature.
- The ±5 cent threshold for "in tune" is fixed and not user-configurable in this iteration.
- The feature is implemented for Android only; iOS or cross-platform support is out of scope.