package com.vloik.strummeter.alerts

import com.vloik.strummeter.data.AlertSettings
import com.vloik.strummeter.data.AlertState
import com.vloik.strummeter.data.BatteryReading
import com.vloik.strummeter.data.ChargeStatus
import com.vloik.strummeter.data.PowerSource
import org.junit.Assert.assertEquals
import org.junit.Test
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

class AlertRulesTest {

    private val settings = AlertSettings(enabled = true, levelPercent = 80, temperatureC = 40)

    private fun reading(
        levelPercent: Float = 50f,
        temperatureC: Float = 30f,
        source: PowerSource = PowerSource.AC,
        currentMa: Int = 2000,
        chargeCounterUah: Int? = 2_000_000,
    ) = BatteryReading(
        levelPercent = levelPercent,
        currentMa = currentMa,
        voltageMv = 4000,
        temperatureC = temperatureC,
        status = if (source == PowerSource.NONE) ChargeStatus.DISCHARGING else ChargeStatus.CHARGING,
        source = source,
        timestampMs = 0,
        chargeCounterUah = chargeCounterUah,
    )

    // decideAlerts

    @Test
    fun `no alerts when the alerts are off`() {
        val state = AlertState(levelAlertSent = true)

        val decision = decideAlerts(reading(levelPercent = 90f, temperatureC = 45f), settings.copy(enabled = false), state)

        assertEquals(AlertDecision(emptyList(), state), decision)
    }

    @Test
    fun `no alerts below the limits`() {
        val decision = decideAlerts(reading(levelPercent = 79f, temperatureC = 39f), settings, AlertState())

        assertEquals(AlertDecision(emptyList(), AlertState()), decision)
    }

    @Test
    fun `level alert when the level reaches the limit`() {
        val decision = decideAlerts(reading(levelPercent = 80f), settings, AlertState())

        assertEquals(listOf(AlertType.LEVEL_REACHED), decision.alerts)
        assertEquals(AlertState(levelAlertSent = true), decision.newState)
    }

    @Test
    fun `level alert comes only one time`() {
        val decision = decideAlerts(reading(levelPercent = 85f), settings, AlertState(levelAlertSent = true))

        assertEquals(AlertDecision(emptyList(), AlertState(levelAlertSent = true)), decision)
    }

    @Test
    fun `level alert can come again after the level goes below the limit`() {
        val below = decideAlerts(reading(levelPercent = 70f), settings, AlertState(levelAlertSent = true))
        val again = decideAlerts(reading(levelPercent = 80f), settings, below.newState)

        assertEquals(AlertState(levelAlertSent = false), below.newState)
        assertEquals(listOf(AlertType.LEVEL_REACHED), again.alerts)
    }

    @Test
    fun `no alerts without a charger, and the level alert waits for the charger`() {
        val unplugged = decideAlerts(reading(levelPercent = 90f, temperatureC = 45f, source = PowerSource.NONE), settings, AlertState())
        val plugged = decideAlerts(reading(levelPercent = 90f), settings, unplugged.newState)

        assertEquals(AlertDecision(emptyList(), AlertState()), unplugged)
        assertEquals(listOf(AlertType.LEVEL_REACHED), plugged.alerts)
    }

    @Test
    fun `hot alert when the temperature reaches the limit`() {
        val decision = decideAlerts(reading(temperatureC = 40f), settings, AlertState())

        assertEquals(listOf(AlertType.BATTERY_HOT), decision.alerts)
        assertEquals(AlertState(temperatureAlertSent = true), decision.newState)
    }

    @Test
    fun `hot alert does not come again while the temperature stays near the limit`() {
        val sent = AlertState(temperatureAlertSent = true)

        // 38.5 °C is below the limit, but not 2 °C below it.
        val decision = decideAlerts(reading(temperatureC = 38.5f), settings, sent)
        val again = decideAlerts(reading(temperatureC = 40f), settings, decision.newState)

        assertEquals(sent, decision.newState)
        assertEquals(emptyList<AlertType>(), again.alerts)
    }

    @Test
    fun `hot alert can come again after the battery cools down by 2 degrees`() {
        val cooled = decideAlerts(reading(temperatureC = 37.9f), settings, AlertState(temperatureAlertSent = true))
        val again = decideAlerts(reading(temperatureC = 40f), settings, cooled.newState)

        assertEquals(AlertState(temperatureAlertSent = false), cooled.newState)
        assertEquals(listOf(AlertType.BATTERY_HOT), again.alerts)
    }

    @Test
    fun `both alerts can come at the same time`() {
        val decision = decideAlerts(reading(levelPercent = 80f, temperatureC = 41f), settings, AlertState())

        assertEquals(listOf(AlertType.LEVEL_REACHED, AlertType.BATTERY_HOT), decision.alerts)
        assertEquals(AlertState(levelAlertSent = true, temperatureAlertSent = true), decision.newState)
    }

    // alertCheckDelay

    @Test
    fun `next check comes when the battery reaches the limit`() {
        // 2 000 000 µAh at 50 % gives 40 000 µAh for each percent. 79 % → 80 % needs 40 000 µAh.
        // At 2 000 000 µA that is 0.02 h, or 72 s.
        val delay = alertCheckDelay(reading(levelPercent = 79f, chargeCounterUah = 3_160_000), settings)

        assertEquals(72.seconds, delay)
    }

    @Test
    fun `next check is not earlier than the minimum`() {
        val delay = alertCheckDelay(reading(levelPercent = 79.9f, chargeCounterUah = 3_196_000), settings)

        assertEquals(MIN_CHECK_DELAY, delay)
    }

    @Test
    fun `next check is not later than the maximum`() {
        assertEquals(MAX_CHECK_DELAY, alertCheckDelay(reading(levelPercent = 20f, chargeCounterUah = 800_000), settings))
    }

    @Test
    fun `next check uses the default without an estimate`() {
        assertEquals(DEFAULT_CHECK_DELAY, alertCheckDelay(reading(levelPercent = 90f), settings))
        assertEquals(DEFAULT_CHECK_DELAY, alertCheckDelay(reading(chargeCounterUah = null), settings))
        assertEquals(5.minutes, DEFAULT_CHECK_DELAY)
    }
}
