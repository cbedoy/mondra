package com.mx.mondra.settings

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ThemeModeTest {

    @Test
    fun defaultIsAuto() {
        assertEquals(ThemeMode.AUTO, ThemeMode.DEFAULT)
    }

    @Test
    fun allThreeValuesExist() {
        val values = ThemeMode.entries.map { it.name }
        assertTrue(values.contains("LIGHT"))
        assertTrue(values.contains("DARK"))
        assertTrue(values.contains("AUTO"))
    }

    @Test
    fun exactlyThreeValues() {
        assertEquals(3, ThemeMode.entries.size)
    }
}
