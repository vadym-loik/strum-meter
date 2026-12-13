package com.vloik.strummeter.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

class ChargeTimeTest {

    // 2 000 000 µAh at 50 % gives 40 000 µAh for each percent.
    private fun reading(
        levelPercent: Float = 50f,
        status: ChargeStatus = ChargeStatus.CHARGING,
        chargeCounterUah: Int? = 2_000_000,
        systemTimeToFull: Duration? = null,
    ) = BatteryReading(
        levelPercent = levelPercent,
        currentMa = 2000,
        voltageMv = 4000,
        temperatureC = 30f,
        status = status,
        source = PowerSource.AC,
        timestampMs = 0,
        chargeCounterUah = chargeCounterUah,
        systemTimeToFull = systemTimeToFull,
    )

    @Test
    fun `time to a level uses the charge per percent and the current`() {
        // 30 % × 40 000 µAh = 1 200 000 µAh. At 2 000 000 µA that is 0.6 h.
        assertEquals(36.minutes, estimateTimeToLevel(50f, 2_000_000, 2000f, 80f))
    }

    @Test
    fun `no time when the battery is at the target already`() {
        assertNull(estimateTimeToLevel(80f, 2_000_000, 2000f, 80f))
        assertNull(estimateTimeToLevel(90f, 2_000_000, 2000f, 80f))
    }

    @Test
    fun `no time without a charge counter, a level, or a charging current`() {
        assertNull(estimateTimeToLevel(50f, null, 2000f, 80f))
        assertNull(estimateTimeToLevel(0f, 2_000_000, 2000f, 80f))
        assertNull(estimateTimeToLevel(50f, 2_000_000, 0f, 80f))
        assertNull(estimateTimeToLevel(50f, 2_000_000, -500f, 80f))
    }

    @Test
    fun `no times when the phone does not charge`() {
        assertEquals(ChargeTimes.NONE, estimateChargeTimes(reading(status = ChargeStatus.DISCHARGING), 2000f))
        assertEquals(ChargeTimes.NONE, estimateChargeTimes(reading(status = ChargeStatus.FULL), 2000f))
    }

    @Test
    fun `own estimate for both times when Android has no estimate`() {
        val times = estimateChargeTimes(reading(), 2000f)

        assertEquals(36.minutes, times.toEightyPercent)
        assertEquals(60.minutes, times.toFull)
    }

    @Test
    fun `the Android estimate comes first for 100 percent`() {
        val times = estimateChargeTimes(reading(systemTimeToFull = 90.minutes), 2000f)

        assertEquals(36.minutes, times.toEightyPercent)
        assertEquals(90.minutes, times.toFull)
    }

    @Test
    fun `80 percent never comes after 100 percent`() {
        val times = estimateChargeTimes(reading(systemTimeToFull = 20.minutes), 2000f)

        assertEquals(20.minutes, times.toEightyPercent)
        assertEquals(20.minutes, times.toFull)
    }

    @Test
    fun `above 80 percent only the time to 100 percent is left`() {
        val times = estimateChargeTimes(reading(levelPercent = 85f, chargeCounterUah = 3_400_000), 2000f)

        assertNull(times.toEightyPercent)
        // 15 % × 40 000 µAh = 600 000 µAh. At 2 000 000 µA that is 0.3 h.
        assertEquals(18.minutes, times.toFull)
    }
}
