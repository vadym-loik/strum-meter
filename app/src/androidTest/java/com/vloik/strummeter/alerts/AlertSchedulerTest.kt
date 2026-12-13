package com.vloik.strummeter.alerts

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
class AlertSchedulerTest {

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val scheduler = WorkManagerAlertScheduler(context)

    @Before
    fun setUp() {
        val configuration = Configuration.Builder()
            .setMinimumLoggingLevel(Log.DEBUG)
            .setExecutor(SynchronousExecutor())
            .build()
        WorkManagerTestInitHelper.initializeTestWorkManager(context, configuration)
    }

    private fun workInfos(): List<WorkInfo> =
        WorkManager.getInstance(context).getWorkInfosForUniqueWork(ALERT_WORK_NAME).get()

    @Test
    fun startPlansACheckThatNeedsACharger() {
        scheduler.start()

        val work = workInfos().single()
        assertEquals(WorkInfo.State.ENQUEUED, work.state)
        assertTrue(work.constraints.requiresCharging())
    }

    @Test
    fun secondStartReplacesTheFirstCheck() {
        scheduler.start()
        scheduler.start()

        assertEquals(1, workInfos().count { it.state == WorkInfo.State.ENQUEUED })
    }

    @Test
    fun stopCancelsTheCheck() {
        scheduler.start()
        scheduler.stop()

        assertEquals(WorkInfo.State.CANCELLED, workInfos().single().state)
    }
}
