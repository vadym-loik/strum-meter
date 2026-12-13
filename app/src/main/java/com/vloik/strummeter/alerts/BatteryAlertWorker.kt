package com.vloik.strummeter.alerts

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.vloik.strummeter.data.AndroidBatteryRepository
import com.vloik.strummeter.data.DataStoreAlertRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first

private const val TAG = "BatteryAlertWorker"

/**
 * One battery check: reads the battery, sends the alerts, and plans the next check.
 * The logic is in AlertRules.kt. This class only connects the parts.
 */
class BatteryAlertWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    // WorkManager creates the worker, so the worker creates its own parts, like MainActivity does.
    private val battery = AndroidBatteryRepository(applicationContext)
    private val alertRepository = DataStoreAlertRepository(applicationContext)
    private val notifier = AlertNotifier(applicationContext)
    private val scheduler = WorkManagerAlertScheduler(applicationContext)

    override suspend fun doWork(): Result = try {
        checkBattery()
        Result.success()
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        // A failed work stops the chain of checks. Retry keeps the alerts working.
        Log.e(TAG, "The battery check failed. WorkManager will retry it.", e)
        Result.retry()
    }

    private suspend fun checkBattery() {
        val settings = alertRepository.settings.first()
        if (!settings.enabled) return

        val reading = battery.readings(intervalMs = 0).first()
        val decision = decideAlerts(reading, settings, alertRepository.state.first())
        decision.alerts.forEach { notifier.show(it, reading) }
        alertRepository.saveState(decision.newState)
        // Last step: if a step above fails, the retry must not leave an extra planned check.
        scheduler.scheduleNext(nextCheckDelay(reading, settings))
    }
}
