package com.mx.mondra.tuner.di

import com.mx.mondra.tuner.audio.AudioCaptureManager
import com.mx.mondra.tuner.domain.NoteResolver
import com.mx.mondra.tuner.domain.PitchDetector

object TunerModule {
    fun provideAudioCaptureManager(): AudioCaptureManager = AudioCaptureManager()
    fun providePitchDetector(): PitchDetector = PitchDetector()
    fun provideNoteResolver(): NoteResolver = NoteResolver()
}
