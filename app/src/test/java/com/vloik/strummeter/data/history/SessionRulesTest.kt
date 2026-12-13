package com.vloik.strummeter.data.history

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.minutes

class SessionRulesTest {

    private val start = 1_800_000_000_000L
    private val minute = 60_000L

    private fun sample(
        minutes: Long,
        level: Float = 50f,
        power: Float = 10f,
        temperature: Float = 30f,
        chargeUah: Int? = 2_000_000,
    ) = HistorySample(start + minutes * minute, level, power, temperature, chargeUah)

    @Test
    fun `a sample within 15 minutes continues the session`() {
        assertTrue(continuesSession(start, start + 2 * minute))
        assertTrue(continuesSession(start, start + SESSION_GAP.inWholeMilliseconds))
    }

    @Test
    fun `a longer gap starts a new session`() {
        assertFalse(continuesSession(start, start + SESSION_GAP.inWholeMilliseconds + 1))
    }

    @Test
    fun `old sessions are older than 90 days`() {
        assertEquals(start - 90.days.inWholeMilliseconds, retentionCutoffMs(start))
    }

    @Test
    fun `summary uses the first and the last sample, also when they are not sorted`() {
        val samples = listOf(
            sample(minutes = 60, level = 80f, chargeUah = 3_200_000),
            sample(minutes = 0, level = 23f, chargeUah = 1_050_000),
            sample(minutes = 30, level = 55f, chargeUah = 2_200_000),
        )

        val summary = summarize(7, samples)!!

        assertEquals(7L, summary.id)
        assertEquals(start, summary.startMs)
        assertEquals(start + 60 * minute, summary.endMs)
        assertEquals(60.minutes, summary.duration)
        assertEquals(23f, summary.startLevelPercent)
        assertEquals(80f, summary.endLevelPercent)
        // 3 200 000 µAh − 1 050 000 µAh = 2 150 mAh.
        assertEquals(2150, summary.chargedMah)
    }

    @Test
    fun `summary gives the maximum power and temperature`() {
        val samples = listOf(
            sample(minutes = 0, power = 12f, temperature = 31f),
            sample(minutes = 2, power = 18.4f, temperature = 33f),
            sample(minutes = 4, power = 9f, temperature = 36.1f),
        )

        val summary = summarize(1, samples)!!

        assertEquals(18.4f, summary.maxPowerW)
        assertEquals(36.1f, summary.maxTemperatureC)
    }

    @Test
    fun `charged mAh needs the charge counter at the start and at the end`() {
        assertNull(summarize(1, listOf(sample(0, chargeUah = null), sample(2)))!!.chargedMah)
        assertNull(summarize(1, listOf(sample(0), sample(2, chargeUah = null)))!!.chargedMah)
    }

    @Test
    fun `charged mAh is never negative`() {
        // The phone can use more power than the charger gives, for example in a game.
        val samples = listOf(sample(0, chargeUah = 2_000_000), sample(2, chargeUah = 1_900_000))

        assertEquals(0, summarize(1, samples)!!.chargedMah)
    }

    @Test
    fun `no summary without samples`() {
        assertNull(summarize(1, emptyList()))
    }
}
