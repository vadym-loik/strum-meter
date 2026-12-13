package com.vloik.strummeter.alerts

import com.vloik.strummeter.data.AlertSettings
import com.vloik.strummeter.data.AlertState
import com.vloik.strummeter.data.BatteryReading
import com.vloik.strummeter.data.PowerSource
import com.vloik.strummeter.data.estimateTimeToLevel
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

enum class AlertType { LEVEL_REACHED, BATTERY_HOT }

/** The alerts to send now, and the new state to save. */
data class AlertDecision(val alerts: List<AlertType>, val newState: AlertState)

/**
 * The temperature must go this much below the limit before the hot alert can come again.
 * Without this margin, a temperature that goes up and down at the limit sends many alerts.
 */
private const val TEMPERATURE_RESET_MARGIN_C = 2f

val MIN_CHECK_DELAY = 1.minutes
val MAX_CHECK_DELAY = 10.minutes
/** When there is no time estimate, for example above the alert level. */
val DEFAULT_CHECK_DELAY = 5.minutes

/**
 * Decides which alerts to send for this reading. The app sends an alert only while the charger is
 * connected, and only one time. The level alert can come again after the level goes below the limit.
 */
fun decideAlerts(reading: BatteryReading, settings: AlertSettings, state: AlertState): AlertDecision {
    if (!settings.enabled) return AlertDecision(emptyList(), state)

    val plugged = reading.source != PowerSource.NONE
    val alerts = mutableListOf<AlertType>()

    val levelReached = reading.levelPercent >= settings.levelPercent
    val levelAlertSent = when {
        !levelReached -> false
        plugged && !state.levelAlertSent -> {
            alerts += AlertType.LEVEL_REACHED
            true
        }
        else -> state.levelAlertSent
    }

    val hot = reading.temperatureC >= settings.temperatureC
    val cooledDown = reading.temperatureC < settings.temperatureC - TEMPERATURE_RESET_MARGIN_C
    val temperatureAlertSent = when {
        cooledDown -> false
        hot && plugged && !state.temperatureAlertSent -> {
            alerts += AlertType.BATTERY_HOT
            true
        }
        else -> state.temperatureAlertSent
    }

    return AlertDecision(alerts, AlertState(levelAlertSent, temperatureAlertSent))
}

/** For the alerts, the next check comes near the time when the battery reaches the alert level. */
fun alertCheckDelay(reading: BatteryReading, settings: AlertSettings): Duration {
    val timeToLevel = estimateTimeToLevel(
        levelPercent = reading.levelPercent,
        chargeCounterUah = reading.chargeCounterUah,
        averageCurrentMa = reading.currentMa.toFloat(),
        targetPercent = settings.levelPercent.toFloat(),
    )
    return (timeToLevel ?: DEFAULT_CHECK_DELAY).coerceIn(MIN_CHECK_DELAY, MAX_CHECK_DELAY)
}
