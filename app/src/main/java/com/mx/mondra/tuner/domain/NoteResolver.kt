package com.mx.mondra.tuner.domain

import kotlin.math.log2
import kotlin.math.round

class NoteResolver(private val a4Frequency: Float = 440f) {

    private val noteNames = arrayOf(
        "C", "C#", "D", "D#", "E", "F", "F#", "G", "G#", "A", "A#", "B"
    )

    fun resolve(frequency: Float): PitchReading {
        val semitones = 12f * log2(frequency / a4Frequency)
        val semitoneIndex = round(semitones).toInt()
        val cents = (semitones - semitoneIndex) * 100f

        // A4 is semitone index 0 → MIDI note 69
        val midiNote = 69 + semitoneIndex
        val octave = (midiNote / 12) - 1
        val noteIndex = ((midiNote % 12) + 12) % 12
        val note = noteNames[noteIndex]

        return PitchReading(
            frequency = frequency,
            note = note,
            octave = octave,
            cents = cents.coerceIn(-50f, 50f),
            confidence = 1f
        )
    }
}