# Constitution: Afinador Cromático

## Architecture
- MVVM estricto: ViewModel no importa nada de Android SDK de audio, solo expone StateFlow
- Lógica de dominio (PitchDetector, NoteResolver) debe ser Kotlin puro, sin Android SDK
- AudioCaptureManager es el único punto de contacto con AudioRecord

## Code Style
- Kotlin idiomático: prefer data classes, sealed classes, extension functions
- Coroutines sobre callbacks, Flow sobre LiveData
- Sin librerías externas de DSP — lógica de pitch detection implementada en casa

## Testing
- Toda lógica de dominio debe tener unit tests en JVM (sin emulador)
- PitchDetector y NoteResolver: cobertura mínima de casos felices + edge cases
- UI tests solo para flujos críticos de permiso

## Dependencies
- Sin Hilt en v1 — DI manual vía TunerModule
- Jetpack Compose BOM siempre actualizado
- Cero dependencias innecesarias — justificar cada librería nueva

## Scope Guards
- Sin uso en segundo plano (v1)
- Sin persistencia de datos (v1)
- Sin soporte para acordes — solo instrumentos monofónicos