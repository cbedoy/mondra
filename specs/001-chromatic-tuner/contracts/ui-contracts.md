# UI Contracts: Afinador Cromático

**Feature**: 001-chromatic-tuner | **Date**: 2026-04-22

Contratos de los composables públicos. Cada contrato define qué parámetros acepta, qué renderiza y qué eventos emite.

---

## TunerScreen

Composable raíz de la pantalla del afinador. Contiene toda la jerarquía de UI.

**Parámetros**:
| Parámetro     | Tipo                      | Descripción                                    |
|---------------|---------------------------|------------------------------------------------|
| `state`       | `TunerState`              | Estado actual del afinador (sealed class)      |
| `onOpenSettings` | `() -> Unit`           | Callback para abrir ajustes del sistema (permisos) |

**Renderizado por estado**:
- `TunerState.NoPermission` → Mensaje explicativo + botón "Abrir ajustes"
- `TunerState.Listening(null)` → Indicador de escucha activa, sin nota
- `TunerState.Listening(reading)` → Nombre de nota, Hz, cents + aguja animada
- `TunerState.Error` → Mensaje de error

**No emite eventos propios** (delega al callback `onOpenSettings`).

---

## TunerNeedle

Indicador visual de desviación de afinación. Dibuja una aguja sobre un arco.

**Parámetros**:
| Parámetro     | Tipo    | Descripción                                              |
|---------------|---------|----------------------------------------------------------|
| `cents`       | Float   | Desviación en cents (-50 a +50)                          |
| `modifier`    | Modifier| Modificador de tamaño/posición estándar de Compose       |

**Comportamiento visual**:
- Centro del arco = 0 cents (afinado perfectamente)
- Rango del arco: -50 cents (extremo izquierdo) a +50 cents (extremo derecho)
- Color de aguja: verde (|cents| ≤ 5), amarillo (5 < |cents| ≤ 20), rojo (|cents| > 20)
- Animación suave entre posiciones con `Animatable<Float>`

**No emite eventos**.

---

## Invariantes de UI

- La aguja solo se renderiza cuando hay una `PitchReading` activa.
- El nombre de nota y la octava se muestran juntos (p. ej. "A4").
- La frecuencia se muestra con 1 decimal (p. ej. "440.0 Hz").
- Los cents se muestran con signo y sin decimales (p. ej. "+3 cents", "-12 cents", "0 cents").
- Cuando no hay señal, la aguja regresa animada al centro.
