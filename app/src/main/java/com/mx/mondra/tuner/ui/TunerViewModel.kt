package com.mx.mondra.tuner.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mx.mondra.tuner.audio.AudioCaptureManager
import com.mx.mondra.tuner.domain.NoteResolver
import com.mx.mondra.tuner.domain.PitchDetector
import com.mx.mondra.tuner.domain.TunerState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import kotlin.math.abs

class TunerViewModel(
    private val audioCaptureManager: AudioCaptureManager = AudioCaptureManager(),
    private val pitchDetector: PitchDetector = PitchDetector(),
    private val noteResolver: NoteResolver = NoteResolver()
) : ViewModel() {

    private val _state = MutableStateFlow<TunerState>(TunerState.Listening())
    val state: StateFlow<TunerState> = _state

    private val _hapticEvents = MutableSharedFlow<Unit>(extraBufferCapacity = 1)
    val hapticEvents: SharedFlow<Unit> = _hapticEvents

    private var wasInTune = false

    fun onPermissionGranted() {
        viewModelScope.launch {
            audioCaptureManager.audioFlow()
                .catch { e -> _state.value = TunerState.Error(e.message ?: "Audio error") }
                .collect { samples ->
                    val frequency = pitchDetector.detect(samples, audioCaptureManager.sampleRate)
                    val reading = if (frequency != null) noteResolver.resolve(frequency) else null
                    _state.value = TunerState.Listening(reading = reading)

                    val isInTune = reading != null && abs(reading.cents) <= 5f
                    if (!wasInTune && isInTune) _hapticEvents.emit(Unit)
                    wasInTune = isInTune
                }
        }
    }

    fun onPermissionDenied() {
        _state.value = TunerState.NoPermission
    }
}
