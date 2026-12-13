package com.vloik.strummeter.monitor

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.vloik.strummeter.alerts.AlertNotifier
import com.vloik.strummeter.alerts.decideAlerts
import com.vloik.strummeter.data.AlertSettings
import com.vloik.strummeter.data.AndroidBatteryRepository
import com.vloik.strummeter.data.BatteryReading
import com.vloik.strummeter.data.DataStoreAlertRepository
import com.vloik.strummeter.data.history.DataStoreHistorySettingsRepository
import com.vloik.strummeter.data.history.HistoryDatabase
import com.vloik.strummeter.data.history.RoomHistoryRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first

private const val TAG = "BatteryMonitorWorker"

/**
 * One battery check: reads the battery, saves a history sample, sends the alerts, and plans the next check.
 * The logic is in AlertRules.kt, MonitorRules.kt, and the history repository. This class only connects the parts.
 */
class BatteryMonitorWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    // WorkManager creates the worker, so the worker creates its own parts, like MainActivity does.
    private val battery = AndroidBatteryRepository(applicationContext)
    private val alertRepository = DataStoreAlertRepository(applicationContext)
    private val historySettings = DataStoreHistorySettingsRepository(applicationContext)
    private val history = RoomHistoryRepository(HistoryDatabase.get(applicationContext))
    private val notifier = AlertNotifier(applicationContext)
    private val scheduler = WorkManagerMonitorScheduler(applicationContext)

    override suspend fun doWork(): Result = try {
        checkBattery()
        Result.success()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        // A failed work stops the chain of checks. Retry keeps the checks working.
        Log.e(TAG, "The battery check failed. WorkManager will retry it.", e)
        Result.retry()
    }

    private suspend fun checkBattery() {
        val alertSettings = alertRepository.settings.first()
        val historyEnabled = historySettings.enabled.first()
        // Both are off: no next check. A change of the settings starts the checks again.
        if (!alertSettings.enabled && !historyEnabled) return

        val reading = battery.readings(intervalMs = 0).first()
        if (historyEnabled) history.record(reading)
        if (alertSettings.enabled) checkAlerts(reading, alertSettings)
        // Last step: if a step above fails, the retry must not leave an extra planned check.
        scheduler.scheduleNext(nextCheckDelay(reading, alertSettings, historyEnabled))
    }

    private suspend fun checkAlerts(reading: BatteryReading, settings: AlertSettings) {
        val decision = decideAlerts(reading, settings, alertRepository.state.first())
        decision.alerts.forEach { notifier.show(it, reading) }
        alertRepository.saveState(decision.newState)
    }
}
