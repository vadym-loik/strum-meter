package com.vloik.strummeter.data

import org.junit.Assert.assertEquals
import org.junit.Test

class BatteryMathTest {

    @Test
    fun microampsAreConvertedToMilliamps() {
        assertEquals(1500, normalizeCurrentMa(1_500_000, isCharging = true))
    }

    @Test
    fun milliampsStayAsTheyAre() {
        assertEquals(1500, normalizeCurrentMa(1500, isCharging = true))
    }

    @Test
    fun flippedSignWhileChargingGivesPositiveValue() {
        assertEquals(2000, normalizeCurrentMa(-2_000_000, isCharging = true))
    }

    @Test
    fun dischargingGivesNegativeValue() {
        assertEquals(-450, normalizeCurrentMa(450_000, isCharging = false))
    }

    @Test
    fun powerUsesCurrentAndVoltage() {
        val reading = BatteryReading(
            levelPercent = 50f,
            currentMa = 2000,
            voltageMv = 4000,
            temperatureC = 30f,
            status = ChargeStatus.CHARGING,
            source = PowerSource.AC,
            timestampMs = 0,
        )
        assertEquals(8f, reading.powerW, 0.001f)
    }
}
