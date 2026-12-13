package com.vloik.strummeter.monitor

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import kotlin.time.Duration
import kotlin.time.toJavaDuration

interface MonitorScheduler {
    /** Checks the battery now, and then again and again while the phone charges. Replaces a planned check. */
    fun start()

    /** Starts the checks only if no check is planned. For the app start. */
    fun ensureRunning()
}

const val MONITOR_WORK_NAME = "battery_monitor"

/**
 * Plans the battery checks with WorkManager. Each check runs only while the phone charges.
 * After a disconnect, the planned check waits. It runs when the charger is connected again.
 * There is no stop: a check that finds the history and the alerts off does not plan a next check.
 */
class WorkManagerMonitorScheduler(private val context: Context) : MonitorScheduler {

    private val workManager: WorkManager get() = WorkManager.getInstance(context)

    override fun start() = enqueue(Duration.ZERO, ExistingWorkPolicy.REPLACE)

    override fun ensureRunning() = enqueue(Duration.ZERO, ExistingWorkPolicy.KEEP)

    /**
     * The worker plans its own next check. APPEND_OR_REPLACE, not REPLACE:
     * REPLACE would cancel the worker that calls this function.
     */
    fun scheduleNext(delay: Duration) = enqueue(delay, ExistingWorkPolicy.APPEND_OR_REPLACE)

    private fun enqueue(delay: Duration, policy: ExistingWorkPolicy) {
        val request = OneTimeWorkRequestBuilder<BatteryMonitorWorker>()
            .setInitialDelay(delay.toJavaDuration())
            .setConstraints(Constraints.Builder().setRequiresCharging(true).build())
            .build()
        workManager.enqueueUniqueWork(MONITOR_WORK_NAME, policy, request)
    }
}
