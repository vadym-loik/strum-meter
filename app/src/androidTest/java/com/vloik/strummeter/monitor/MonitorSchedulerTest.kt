package com.vloik.strummeter.monitor

import android.util.Log
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import androidx.work.Configuration
import androidx.work.WorkInfo
import androidx.work.WorkManager
import androidx.work.testing.SynchronousExecutor
import androidx.work.testing.WorkManagerTestInitHelper
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

/** Uses the test WorkManager, so the real battery checks do not run. */
@RunWith(AndroidJUnit4::class)
class MonitorSchedulerTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val scheduler = WorkManagerMonitorScheduler(context)

    @Before
    fun setUp() {
        val configuration = Configuration.Builder()
            .setMinimumLoggingLevel(Log.DEBUG)
            .setExecutor(SynchronousExecutor())
            .build()
        WorkManagerTestInitHelper.initializeTestWorkManager(context, configuration)
    }

    private fun workInfos(): List<WorkInfo> =
        WorkManager.getInstance(context).getWorkInfosForUniqueWork(MONITOR_WORK_NAME).get()

    private fun enqueued(): List<WorkInfo> = workInfos().filter { it.state == WorkInfo.State.ENQUEUED }

    @Test
    fun startPlansACheckThatNeedsACharger() {
        scheduler.start()

        val work = enqueued().single()
        assertTrue(work.constraints.requiresCharging())
    }

    @Test
    fun secondStartReplacesTheFirstCheck() {
        scheduler.start()
        val first = enqueued().single().id

        scheduler.start()

        val second = enqueued().single().id
        assertTrue(first != second)
    }

    @Test
    fun ensureRunningKeepsThePlannedCheck() {
        scheduler.start()
        val planned = enqueued().single().id

        scheduler.ensureRunning()

        assertEquals(planned, enqueued().single().id)
    }

    @Test
    fun ensureRunningStartsTheChecksWhenNothingIsPlanned() {
        scheduler.ensureRunning()

        assertEquals(1, enqueued().size)
    }
}
