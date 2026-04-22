package com.mx.mondra.tuner.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import kotlin.math.sin
import kotlin.math.PI

class PitchDetectorTest {

    private val detector = PitchDetector()
    private val sampleRate = 44100

    private fun generateSine(frequency: Double, numSamples: Int): ShortArray {
        return ShortArray(numSamples) { i ->
            (Short.MAX_VALUE * sin(2.0 * PI * frequency * i / sampleRate)).toInt().toShort()
        }
    }

    @Test
    fun `detects A4 440 Hz`() {
        val samples = generateSine(440.0, 4096)
        val result = detector.detect(samples, sampleRate)
        assertNotNull(result)
        assertEquals(440f, result!!, 5f)
    }

    @Test
    fun `detects E2 82 Hz`() {
        val samples = generateSine(82.41, 4096)
        val result = detector.detect(samples, sampleRate)
        assertNotNull(result)
        assertEquals(82.41f, result!!, 3f)
    }

    @Test
    fun `returns null for silence`() {
        val silence = ShortArray(4096) { 0 }
        val result = detector.detect(silence, sampleRate)
        assertNull(result)
    }

    @Test
    fun `detects C4 261 Hz`() {
        val samples = generateSine(261.63, 4096)
        val result = detector.detect(samples, sampleRate)
        assertNotNull(result)
        assertEquals(261.63f, result!!, 5f)
    }
}
