package com.mx.mondra.tuner.ui

import com.mx.mondra.tuner.audio.AudioCaptureManager
import com.mx.mondra.tuner.domain.NoteResolver
import com.mx.mondra.tuner.domain.PitchDetector
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever

@OptIn(ExperimentalCoroutinesApi::class)
class TunerViewModelHapticTest {

    // Both the TestScope and viewModelScope (via Dispatchers.Main) share this
    // UnconfinedTestDispatcher, so coroutines run eagerly and subscribe before
    // the audio flow emits — preventing silent event drops.
    private val testDispatcher = UnconfinedTestDispatcher()

    private val sampleRate = 44100

    // 440 Hz = A4, 0 cents — in tune (abs(cents) <= 5)
    // 442 Hz ≈ +7.8 cents relative to A4 — out of tune (abs(cents) > 5)
    private val inTune = 440f
    private val outOfTune = 442f

    @Before
    fun setUp() {
        Dispatchers.setMain(testDispatcher)
    }

    @After
    fun tearDown() {
        Dispatchers.resetMain()
    }

    private fun buildViewModel(frequencies: List<Float?>): TunerViewModel {
        val audioCaptureManager = mock<AudioCaptureManager>()
        val pitchDetector = mock<PitchDetector>()

        whenever(audioCaptureManager.sampleRate).thenReturn(sampleRate)
        whenever(audioCaptureManager.audioFlow()).thenReturn(
            flow { frequencies.forEach { emit(ShortArray(0)) } }
        )

        var index = 0
        whenever(pitchDetector.detect(any(), any())).thenAnswer {
            frequencies.getOrNull(index++)
        }

        return TunerViewModel(audioCaptureManager, pitchDetector, NoteResolver())
    }

    @Test
    fun emitsOnceWhenEnteringInTuneZone() = runTest(testDispatcher) {
        val events = mutableListOf<Unit>()
        val vm = buildViewModel(listOf(outOfTune, inTune))

        val job = launch { vm.hapticEvents.collect { events.add(Unit) } }
        vm.onPermissionGranted()
        job.cancel()

        assertEquals(1, events.size)
    }

    @Test
    fun doesNotEmitWhileStayingInTuneZone() = runTest(testDispatcher) {
        val events = mutableListOf<Unit>()
        val vm = buildViewModel(listOf(outOfTune, inTune, inTune, inTune))

        val job = launch { vm.hapticEvents.collect { events.add(Unit) } }
        vm.onPermissionGranted()
        job.cancel()

        assertEquals(1, events.size)
    }

    @Test
    fun emitsAgainAfterReentry() = runTest(testDispatcher) {
        val events = mutableListOf<Unit>()
        val vm = buildViewModel(listOf(outOfTune, inTune, outOfTune, inTune))

        val job = launch { vm.hapticEvents.collect { events.add(Unit) } }
        vm.onPermissionGranted()
        job.cancel()

        assertEquals(2, events.size)
    }

    @Test
    fun doesNotEmitWhenNoSignal() = runTest(testDispatcher) {
        val events = mutableListOf<Unit>()
        val vm = buildViewModel(listOf(null, null, null))

        val job = launch { vm.hapticEvents.collect { events.add(Unit) } }
        vm.onPermissionGranted()
        job.cancel()

        assertEquals(0, events.size)
    }
}
