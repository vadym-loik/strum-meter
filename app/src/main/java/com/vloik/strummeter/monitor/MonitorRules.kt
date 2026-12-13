package com.vloik.strummeter.monitor

import com.vloik.strummeter.alerts.MAX_CHECK_DELAY
import com.vloik.strummeter.alerts.alertCheckDelay
import com.vloik.strummeter.data.AlertSettings
import com.vloik.strummeter.data.BatteryReading
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

/** The history saves one sample about this often while the phone charges. */
val HISTORY_SAMPLE_INTERVAL = 2.minutes

/** The next check comes for the alerts or for the history, whichever needs it first. */
fun nextCheckDelay(reading: BatteryReading, alertSettings: AlertSettings, historyEnabled: Boolean): Duration {
    val alertDelay = if (alertSettings.enabled) alertCheckDelay(reading, alertSettings) else MAX_CHECK_DELAY
    return if (historyEnabled) minOf(alertDelay, HISTORY_SAMPLE_INTERVAL) else alertDelay
}
