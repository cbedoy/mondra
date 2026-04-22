# Research: Afinador Cromático

**Feature**: 001-chromatic-tuner | **Date**: 2026-04-22

## Decisión 1: Algoritmo de detección de tono

**Decision**: Algoritmo YIN (de Cheveigné & Kawahara, 2002)

**Rationale**: YIN opera en el dominio del tiempo mediante diferencias cuadráticas acumulativas, lo que lo hace preciso para instrumentos monofónicos (guitarra, viento, voz) con errores típicos de < 1 cent. Su complejidad es O(N) por ventana — adecuado para audio en tiempo real en Android sin GPU. Implementable en Kotlin puro sin bibliotecas nativas.

**Alternatives considered**:
- FFT/HPS (Harmonic Product Spectrum): Más rápido pero menos preciso en frecuencias bajas y requiere ventana más grande.
- Autocorrelación simple: Más sencilla pero propensa a octave errors.
- Librería externa (TarsosDSP): Añade 500 KB+ al APK y complejidad de integración; innecesario para caso de uso simple.

**Parameters**:
- Frecuencia de muestreo: 44100 Hz
- Tamaño de buffer: 4096 muestras (~93 ms de audio por ventana)
- Threshold YIN: 0.15 (balance entre sensibilidad y false positives)
- Solapamiento de ventanas: 50% para latencia ~46 ms

---

## Decisión 2: Captura de audio en Android

**Decision**: `AudioRecord` de bajo nivel con buffer de lectura en coroutine dedicada (`Dispatchers.IO`)

**Rationale**: `AudioRecord` ofrece acceso directo a muestras PCM con latencia mínima. El buffer de lectura se expone como `Flow<ShortArray>` que el ViewModel consume con `collectAsStateWithLifecycle`. Esto desacopla la capa de hardware de la UI y es testeable.

**Alternatives considered**:
- `MediaRecorder`: Solo graba a archivo, no sirve para análisis en tiempo real.
- `AudioEffect` + `Visualizer`: Solo disponible para audio reproducido, no para entrada de micrófono.
- Oboe (NDK): Latencia ultra-baja pero requiere C++/JNI, complejidad injustificada para > 200 ms target.

**Configuration**:
- Channel: `CHANNEL_IN_MONO`
- Encoding: `ENCODING_PCM_16BIT`
- Sample rate: 44100 Hz
- Buffer size: `AudioRecord.getMinBufferSize()` × 2 como mínimo

---

## Decisión 3: Conversión frecuencia → nota y cents

**Decision**: Cálculo matemático directo basado en A4 = 440 Hz

**Rationale**: La fórmula `semitones = 12 × log2(f / 440)` da el número de semitonos desde A4. Con esto se obtiene el índice de nota (módulo 12) y los cents de desviación (fracción × 100). No requiere tabla de búsqueda grande ni dependencia externa.

**Note names**: `["C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B"]` — escala cromática estándar con sostenidos (no bemoles).

**Frecuency range handled**: 20 Hz – 8000 Hz; fuera de rango → estado `NO_SIGNAL`.

---

## Decisión 4: Indicador visual

**Decision**: Canvas personalizado con aguja animada usando `Animatable` de Compose

**Rationale**: Un `Canvas` composable que dibuja una aguja giratoria proporciona feedback analógico inmediato que los músicos reconocen. `Animatable<Float>` con `animateTo` suaviza el movimiento entre lecturas. Es suficientemente simple para implementar sin librerías de gráficos.

**Color scheme**:
- Verde: desviación ≤ ±5 cents (afinado)
- Amarillo: ±5 a ±20 cents
- Rojo: > ±20 cents

**Alternatives considered**:
- Barra horizontal (LinearProgressIndicator): Menos intuitiva para músicos acostumbrados a afinadores analógicos.
- Librería de gráficos (MPAndroidChart, Vico): Exceso de funcionalidad para este uso.

---

## Decisión 5: Gestión de permisos

**Decision**: `ActivityResultContracts.RequestPermission` con Compose `LaunchedEffect`

**Rationale**: API moderna de permisos sin deprecated `onRequestPermissionsResult`. Se integra limpiamente con el ciclo de vida de Compose. Si el permiso es denegado permanentemente, se muestra un estado de error con enlace a ajustes del sistema (`Settings.ACTION_APPLICATION_DETAILS_SETTINGS`).

---

## Decisión 6: Gestión del ciclo de vida del audio

**Decision**: Iniciar/detener `AudioRecord` en `onResume`/`onPause` del ViewModel observando el `Lifecycle`

**Rationale**: Liberar el micrófono cuando la app pasa a segundo plano es obligatorio para no bloquear otras apps (llamadas, asistentes de voz). `ViewModel.viewModelScope` + `repeatOnLifecycle(STARTED)` gestiona esto automáticamente.
