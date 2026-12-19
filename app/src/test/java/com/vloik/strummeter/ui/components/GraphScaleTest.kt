package com.vloik.strummeter.ui.components

import org.junit.Assert.assertEquals
import org.junit.Assert.assertThrows
import org.junit.Test
import java.util.Locale

class GraphScaleTest {

    // niceAxisMax

    @Test
    fun `the axis maximum is the next nice number`() {
        assertEquals(20f, niceAxisMax(15.6f))
        assertEquals(5f, niceAxisMax(4.5f))
        assertEquals(50f, niceAxisMax(33f))
        assertEquals(0.5f, niceAxisMax(0.3f), 0.0001f)
    }

    @Test
    fun `a nice number stays the same`() {
        assertEquals(10f, niceAxisMax(10f))
        assertEquals(20f, niceAxisMax(20f))
        assertEquals(100f, niceAxisMax(100f))
    }

    @Test
    fun `no values or zero give an axis to 1`() {
        assertEquals(1f, niceAxisMax(0f))
        assertEquals(1f, niceAxisMax(-3f))
    }

    // axisTicks and formatAxisValue

    @Test
    fun `three ticks from zero to the maximum`() {
        assertEquals(listOf(0f, 10f, 20f), axisTicks(20f))
    }

    @Test
    fun `labels have only the decimals that they need`() {
        val previous = Locale.getDefault()
        Locale.setDefault(Locale.US)
        try {
            assertEquals("20 W", formatAxisValue(20f, "W"))
            assertEquals("2.5 W", formatAxisValue(2.5f, "W"))
            assertEquals("0.25 W", formatAxisValue(0.25f, "W"))
            assertEquals("50 %", formatAxisValue(50f, "%"))
        } finally {
            Locale.setDefault(previous)
        }
    }

    // recentValuePoints

    @Test
    fun `a full history fills the graph from the left edge to the right edge`() {
        val points = recentValuePoints(listOf(1f, 2f, 3f), slots = 3)

        assertEquals(listOf(0f, 0.5f, 1f), points.map { it.x })
        assertEquals(listOf(1f, 2f, 3f), points.map { it.y })
    }

    @Test
    fun `a short history starts later and ends at the right edge`() {
        val points = recentValuePoints(listOf(7f, 8f), slots = 5)

        assertEquals(listOf(0.75f, 1f), points.map { it.x })
    }

    @Test
    fun `a graph needs two slots`() {
        assertThrows(IllegalArgumentException::class.java) { recentValuePoints(listOf(1f), slots = 1) }
    }

    // timedPoints

    @Test
    fun `points are at their real time`() {
        // Samples at 0, 1, and 4 minutes: the second point is at one quarter of the width.
        val points = timedPoints(listOf(0L, 60_000L, 240_000L), listOf(10f, 12f, 8f))

        assertEquals(listOf(0f, 0.25f, 1f), points.map { it.x })
    }

    @Test
    fun `points with the same time are spread evenly`() {
        val points = timedPoints(listOf(5L, 5L, 5L), listOf(1f, 2f, 3f))

        assertEquals(listOf(0f, 0.5f, 1f), points.map { it.x })
    }

    @Test
    fun `each value needs a time`() {
        assertThrows(IllegalArgumentException::class.java) { timedPoints(listOf(1L), listOf(1f, 2f)) }
    }
}
