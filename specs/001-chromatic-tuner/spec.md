# Feature Specification: Afinador Cromático

**Feature Branch**: `001-chromatic-tuner`  
**Created**: 2026-04-22  
**Status**: Draft  
**Input**: User description: "Afinador cromático para músicos. Usa el micrófono del dispositivo para detectar la nota que se está tocando en tiempo real, muestra la nota más cercana (A-G con sostenidos), la frecuencia en Hz, y qué tan desafinado está (cents arriba o abajo). UI simple con aguja o indicador visual."

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Detección de nota en tiempo real (Priority: P1)

Un músico abre la app, concede permiso al micrófono y toca una nota en su instrumento. La app detecta la nota, muestra el nombre (p. ej. "A#"), la frecuencia en Hz y la desviación en cents, actualizándose continuamente mientras toca.

**Why this priority**: Es la funcionalidad central sin la cual la app no tiene valor. Todo lo demás depende de que la detección funcione.

**Independent Test**: Se puede probar tocando un tono conocido (por ejemplo, La 440 Hz) y verificar que la app muestra "A", "440.0 Hz" y "0 cents".

**Acceptance Scenarios**:

1. **Given** el micrófono está activo, **When** el músico toca La 440 Hz, **Then** la app muestra "A", "440.0 Hz" y "0 cents" con actualización continua.
2. **Given** el micrófono está activo, **When** el músico toca una nota ligeramente sostenida (p. ej. 445 Hz), **Then** la app muestra "A", "445.0 Hz" y aproximadamente "+19 cents".
3. **Given** el micrófono está activo, **When** no hay sonido detectado, **Then** la app no muestra nota activa y el indicador permanece neutral.

---

### User Story 2 - Indicador visual de afinación (Priority: P2)

El músico puede ver de un vistazo si está afinado, por encima o por debajo de la nota objetivo mediante una aguja o barra visual que se desplaza de izquierda (bemol) a derecha (sostenido) con el centro marcando la afinación exacta.

**Why this priority**: El feedback visual instantáneo es clave para usar el afinador mientras se toca, sin necesidad de leer números.

**Independent Test**: Se puede probar verificando que al tocar una nota baja la aguja apunta a la izquierda y al tocar una nota alta apunta a la derecha.

**Acceptance Scenarios**:

1. **Given** se detecta una nota afinada (0 ±5 cents), **When** se muestra el indicador, **Then** la aguja/barra está centrada y se resalta en verde.
2. **Given** se detecta una nota por encima (+20 cents), **When** se muestra el indicador, **Then** la aguja/barra se desplaza a la derecha y se resalta en amarillo o rojo.
3. **Given** se detecta una nota por debajo (-20 cents), **When** se muestra el indicador, **Then** la aguja/barra se desplaza a la izquierda y se resalta en amarillo o rojo.

---

### User Story 3 - Permiso de micrófono y primer uso (Priority: P3)

Al abrir la app por primera vez, se le solicita al músico permiso para usar el micrófono. Si lo concede, la app inicia la detección automáticamente. Si lo deniega, la app muestra un mensaje explicativo con opción de ir a ajustes.

**Why this priority**: Necesario para la experiencia de onboarding, pero solo ocurre una vez.

**Independent Test**: Se puede probar instalando la app en un dispositivo limpio y verificando el flujo de permisos.

**Acceptance Scenarios**:

1. **Given** es el primer uso, **When** el usuario abre la app, **Then** se solicita permiso de micrófono antes de iniciar la detección.
2. **Given** el permiso fue concedido, **When** el usuario abre la app, **Then** la detección inicia automáticamente sin volver a solicitar permiso.
3. **Given** el permiso fue denegado, **When** el usuario abre la app, **Then** se muestra un mensaje claro explicando por qué se necesita el micrófono y un enlace a los ajustes del sistema.

---

### Edge Cases

- ¿Qué ocurre cuando hay mucho ruido ambiental y no se puede determinar una nota clara?
- ¿Qué pasa si el micrófono es bloqueado por otra app mientras el afinador está activo?
- ¿Cómo se comporta la app con frecuencias fuera del rango de notas musicales estándar (< 20 Hz o > 8000 Hz)?
- ¿Qué sucede cuando se detectan múltiples frecuencias simultáneamente (acordes)?

## Requirements *(mandatory)*

### Functional Requirements

- **FR-001**: El sistema DEBE capturar audio del micrófono del dispositivo de forma continua mientras la app está en primer plano.
- **FR-002**: El sistema DEBE detectar la frecuencia fundamental del sonido captado en tiempo real, con una latencia máxima de 200 ms.
- **FR-003**: El sistema DEBE identificar la nota musical más cercana (A–G con sostenidos, escala cromática de 12 notas) a la frecuencia detectada.
- **FR-004**: El sistema DEBE calcular y mostrar la desviación en cents entre la frecuencia detectada y la nota más cercana (rango: -50 a +50 cents).
- **FR-005**: El sistema DEBE mostrar la frecuencia detectada en Hz con al menos un decimal de precisión.
- **FR-006**: El sistema DEBE mostrar un indicador visual (aguja o barra) que represente la desviación en cents, con el centro indicando afinación perfecta.
- **FR-007**: El sistema DEBE solicitar y gestionar el permiso de uso del micrófono conforme a las políticas del sistema operativo.
- **FR-008**: El sistema DEBE mostrar un estado "sin señal" cuando no se detecta un tono claro (p. ej. silencio o ruido no tonal).
- **FR-009**: La escala de referencia predeterminada DEBE ser A4 = 440 Hz.

### Key Entities

- **Nota musical**: Nombre de la nota (A–G con sostenidos: A, A#, B, C, C#, D, D#, E, F, F#, G, G#), octava, y frecuencia de referencia.
- **Lectura de afinación**: Frecuencia detectada (Hz), nota más cercana, desviación en cents, y timestamp de la detección.
- **Estado del afinador**: Activo/inactivo, permiso de micrófono concedido/denegado, señal detectada/sin señal.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: El músico ve la nota, la frecuencia y la desviación actualizados en menos de 200 ms desde que toca la nota.
- **SC-002**: La detección de nota es precisa al 100% para notas sostenidas de instrumentos monofónicos en condiciones de bajo ruido ambiental.
- **SC-003**: La desviación en cents es precisa dentro de ±2 cents para frecuencias en el rango de 80 Hz a 1500 Hz.
- **SC-004**: El 90% de los músicos puede empezar a usar el afinador sin instrucciones adicionales dentro de los primeros 30 segundos.
- **SC-005**: La app responde al cambio de nota en menos de 300 ms en condiciones normales de uso.

## Assumptions

- El dispositivo cuenta con un micrófono funcional y el usuario puede conceder permisos de audio.
- El afinador está optimizado para instrumentos monofónicos (guitarra, violín, trompeta, voz, etc.); los acordes o sonidos polifónicos no son un caso de uso primario.
- La frecuencia de referencia estándar es A4 = 440 Hz; no se requiere afinación temperada personalizada en la primera versión.
- El rango de detección de notas útil es de aproximadamente 80 Hz (E2) a 1500 Hz (F#6), cubriendo la mayoría de los instrumentos comunes.
- El uso en segundo plano (pantalla apagada o app minimizada) está fuera del alcance de la primera versión.
- No se requiere historial de sesiones ni almacenamiento de datos de afinación.