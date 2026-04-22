package com.mx.mondra.tuner.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class NoteResolverTest {

    private val resolver = NoteResolver()

    @Test
    fun `A4 440Hz resolves to A octave 4 zero cents`() {
        val reading = resolver.resolve(440f)
        assertEquals("A", reading.note)
        assertEquals(4, reading.octave)
        assertEquals(0f, reading.cents, 1f)
    }

    @Test
    fun `A4 sharp 445Hz shows positive cents`() {
        val reading = resolver.resolve(445f)
        assertEquals("A", reading.note)
        assert(reading.cents > 0) { "Expected positive cents, got ${reading.cents}" }
    }

    @Test
    fun `A4 flat 435Hz shows negative cents`() {
        val reading = resolver.resolve(435f)
        assertEquals("A", reading.note)
        assert(reading.cents < 0) { "Expected negative cents, got ${reading.cents}" }
    }

    @Test
    fun `C4 261Hz resolves to C octave 4`() {
        val reading = resolver.resolve(261.63f)
        assertEquals("C", reading.note)
        assertEquals(4, reading.octave)
        assertEquals(0f, reading.cents, 5f)
    }

    @Test
    fun `A#4 466Hz resolves to A# octave 4`() {
        val reading = resolver.resolve(466.16f)
        assertEquals("A#", reading.note)
        assertEquals(4, reading.octave)
        assertEquals(0f, reading.cents, 5f)
    }

    @Test
    fun `cents stays within minus 50 to plus 50 range`() {
        listOf(220f, 261.63f, 329.63f, 440f, 880f).forEach { freq ->
            val reading = resolver.resolve(freq)
            assert(reading.cents >= -50f && reading.cents <= 50f) {
                "cents out of range for $freq Hz: ${reading.cents}"
            }
        }
    }
}