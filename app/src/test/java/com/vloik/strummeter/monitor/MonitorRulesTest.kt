package com.vloik.strummeter.monitor

import com.vloik.strummeter.alerts.DEFAULT_CHECK_DELAY
import com.vloik.strummeter.alerts.MAX_CHECK_DELAY
import com.vloik.strummeter.alerts.MIN_CHECK_DELAY
import com.vloik.strummeter.data.AlertSettings
import com.vloik.strummeter.data.BatteryReading
import com.vloik.strummeter.data.ChargeStatus
import com.vloik.strummeter.data.PowerSource
import org.junit.Assert.assertEquals
import org.junit.Test

class MonitorRulesTest {

    private val alertsOn = AlertSettings(enabled = true, levelPercent = 80)
    private val alertsOff = AlertSettings(enabled = false)

    private fun reading(levelPercent: Float, chargeCounterUah: Int? = null) = BatteryReading(
        levelPercent = levelPercent,
        currentMa = 2000,
        voltageMv = 4000,
        temperatureC = 30f,
        status = ChargeStatus.CHARGING,
        source = PowerSource.AC,
        timestampMs = 0,
        chargeCounterUah = chargeCounterUah,
    )

    @Test
    fun `only the alerts use the alert delay`() {
        // No charge counter: the alerts use the default delay.
        assertEquals(DEFAULT_CHECK_DELAY, nextCheckDelay(reading(50f), alertsOn, historyEnabled = false))
    }

    @Test
    fun `the history checks at least every 2 minutes`() {
        assertEquals(HISTORY_SAMPLE_INTERVAL, nextCheckDelay(reading(50f), alertsOn, historyEnabled = true))
        assertEquals(HISTORY_SAMPLE_INTERVAL, nextCheckDelay(reading(50f), alertsOff, historyEnabled = true))
    }

    @Test
    fun `an alert that comes soon makes the check earlier than the history interval`() {
        // 3 196 000 µAh at 79.9 %: 0.1 % more needs 4 000 µAh. That is 7.2 s at 2 A, so the minimum of 1 minute.
        val delay = nextCheckDelay(reading(79.9f, chargeCounterUah = 3_196_000), alertsOn, historyEnabled = true)

        assertEquals(MIN_CHECK_DELAY, delay)
    }

    @Test
    fun `the alert delay is not longer than the maximum`() {
        assertEquals(MAX_CHECK_DELAY, nextCheckDelay(reading(20f, chargeCounterUah = 800_000), alertsOn, historyEnabled = false))
    }
}
