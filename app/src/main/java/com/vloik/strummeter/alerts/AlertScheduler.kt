package com.vloik.strummeter.alerts

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import kotlin.time.Duration
import kotlin.time.toJavaDuration

interface AlertScheduler {
    /** Checks the battery now, and then again and again while the phone charges. */
    fun start()

    /** Stops all planned checks. */
    fun stop()
}

const val ALERT_WORK_NAME = "battery_alerts"

/**
 * Plans the battery checks with WorkManager. Each check runs only while the phone charges.
 * After a disconnect, the planned check waits. It runs when the charger is connected again.
 */
class WorkManagerAlertScheduler(private val context: Context) : AlertScheduler {

    private val workManager: WorkManager get() = WorkManager.getInstance(context)

    /** REPLACE: a new start removes the check that is planned now. */
    override fun start() = enqueue(Duration.ZERO, ExistingWorkPolicy.REPLACE)

    override fun stop() {
        workManager.cancelUniqueWork(ALERT_WORK_NAME)
    }

    /**
     * The worker plans its own next check. APPEND_OR_REPLACE, not REPLACE:
     * REPLACE would cancel the worker that calls this function.
     */
    fun scheduleNext(delay: Duration) = enqueue(delay, ExistingWorkPolicy.APPEND_OR_REPLACE)

    private fun enqueue(delay: Duration, policy: ExistingWorkPolicy) {
        val request = OneTimeWorkRequestBuilder<BatteryAlertWorker>()
            .setInitialDelay(delay.toJavaDuration())
            .setConstraints(Constraints.Builder().setRequiresCharging(true).build())
            .build()
        workManager.enqueueUniqueWork(ALERT_WORK_NAME, policy, request)
    }
}
