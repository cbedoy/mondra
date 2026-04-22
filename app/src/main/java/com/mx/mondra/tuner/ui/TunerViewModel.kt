package com.mx.mondra.tuner.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mx.mondra.tuner.audio.AudioCaptureManager
import com.mx.mondra.tuner.domain.NoteResolver
import com.mx.mondra.tuner.domain.PitchDetector
import com.mx.mondra.tuner.domain.TunerState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

class TunerViewModel(
    private val audioCaptureManager: AudioCaptureManager = AudioCaptureManager(),
    private val pitchDetector: PitchDetector = PitchDetector(),
    private val noteResolver: NoteResolver = NoteResolver()
) : ViewModel() {

    private val _state = MutableStateFlow<TunerState>(TunerState.Listening())
    val state: StateFlow<TunerState> = _state

    fun onPermissionGranted() {
        viewModelScope.launch {
            audioCaptureManager.audioFlow()
                .catch { e -> _state.value = TunerState.Error(e.message ?: "Audio error") }
                .collect { samples ->
                    val frequency = pitchDetector.detect(samples, audioCaptureManager.sampleRate)
                    _state.value = if (frequency != null) {
                        TunerState.Listening(reading = noteResolver.resolve(frequency))
                    } else {
                        TunerState.Listening(reading = null)
                    }
                }
        }
    }

    fun onPermissionDenied() {
        _state.value = TunerState.NoPermission
    }
}