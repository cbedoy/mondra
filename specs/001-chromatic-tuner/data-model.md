# Data Model: Afinador Cromático

**Feature**: 001-chromatic-tuner | **Date**: 2026-04-22

## Entidades del dominio

### PitchReading

Representa una lectura puntual del tono detectado.

| Campo        | Tipo    | Descripción                                      | Restricciones              |
|--------------|---------|--------------------------------------------------|----------------------------|
| `frequency`  | Float   | Frecuencia detectada en Hz                       | > 0; rango útil: 20–8000   |
| `note`       | String  | Nombre de la nota más cercana (p. ej. "A#")      | Uno de los 12 nombres       |
| `octave`     | Int     | Octava de la nota (p. ej. 4 para A4)             | 0–8                        |
| `cents`      | Float   | Desviación respecto a la nota exacta             | -50.0 a +50.0              |
| `confidence` | Float   | Nivel de confianza del algoritmo YIN (0.0–1.0)   | 0.0 = baja, 1.0 = perfecta |

**Invariantes**:
- Si `confidence < 0.85`, la lectura se descarta y el estado pasa a `NO_SIGNAL`.
- `cents` siempre está en el rango [-50, +50]; la nota ya absorbió los semitonos completos.

---

### TunerState

Estado observable que la UI consume.

```
TunerState (sealed class)
├── NoPermission          — Micrófono sin permiso concedido
├── Listening             — Micrófono activo, esperando señal
│   └── reading: PitchReading?   — null = sin señal clara todavía
└── Error(message: String) — Error irrecuperable de AudioRecord
```

**Transiciones de estado**:

```
         ┌─────────────────────────────────────────┐
         │                                         │
    App inicia                               Permiso revocado
         │                                         │
         ▼                                         │
   NoPermission ──── Permiso concedido ────► Listening
                                                │
                                   ┌────────────┴──────────────┐
                                   │                           │
                               señal tonal                 sin señal
                                   │                           │
                                   ▼                           ▼
                         Listening(reading=               Listening(reading=
                           PitchReading(...))                  null)
```

---

### AudioBuffer

Buffer interno de trabajo (no expuesto a la UI).

| Campo      | Tipo          | Descripción                    |
|------------|---------------|--------------------------------|
| `samples`  | ShortArray    | Muestras PCM del micrófono     |
| `size`     | Int           | Número de muestras válidas     |
| `sampleRate` | Int         | Frecuencia de muestreo (Hz)    |

---

## Flujo de datos

```
Micrófono (hardware)
        │  PCM 16-bit mono @44100 Hz
        ▼
AudioCaptureManager
  └─ produce Flow<ShortArray>   (buffer = 4096 samples ~93 ms)
        │
        ▼
PitchDetector.detect(samples): Float?
  └─ algoritmo YIN
  └─ retorna null si confidence < threshold
        │
        ▼
NoteResolver.resolve(frequency): PitchReading
  └─ calcula nota, octava, cents
        │
        ▼
TunerViewModel
  └─ _state: StateFlow<TunerState>
        │
        ▼
TunerScreen (Compose)
  └─ TunerNeedle (Canvas animado)
  └─ Texto: nota, Hz, cents
```

---

## Constantes de referencia

| Constante              | Valor     | Descripción                             |
|------------------------|-----------|-----------------------------------------|
| `A4_FREQUENCY`         | 440.0 Hz  | Referencia de afinación estándar        |
| `SEMITONES_PER_OCTAVE` | 12        | Escala cromática                        |
| `CENTS_PER_SEMITONE`   | 100       | Definición de cent                      |
| `SAMPLE_RATE`          | 44100 Hz  | Frecuencia de muestreo                  |
| `BUFFER_SIZE`          | 4096      | Muestras por ventana de análisis        |
| `YIN_THRESHOLD`        | 0.15      | Umbral de confianza YIN                 |
| `TUNED_THRESHOLD_CENTS`| 5.0       | Margen para indicador "afinado" (verde) |
