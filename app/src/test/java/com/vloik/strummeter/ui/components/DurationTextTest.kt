package com.vloik.strummeter.ui.components

import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

class DurationTextTest {

    @Test
    fun `full minutes stay the same`() {
        assertEquals(25L, roundUpToMinutes(25.minutes))
    }

    @Test
    fun `part of a minute rounds up`() {
        assertEquals(26L, roundUpToMinutes(25.minutes + 1.seconds))
    }

    @Test
    fun `less than a minute gives 1 minute, not 0`() {
        assertEquals(1L, roundUpToMinutes(10.seconds))
        assertEquals(1L, roundUpToMinutes(0.seconds))
    }
}
