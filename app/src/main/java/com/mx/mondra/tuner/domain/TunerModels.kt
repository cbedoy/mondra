package com.mx.mondra.tuner.domain

data class PitchReading(
    val frequency: Float,
    val note: String,
    val octave: Int,
    val cents: Float,
    val confidence: Float
)

sealed class TunerState {
    object NoPermission : TunerState()
    data class Listening(val reading: PitchReading? = null) : TunerState()
    data class Error(val message: String) : TunerState()
}