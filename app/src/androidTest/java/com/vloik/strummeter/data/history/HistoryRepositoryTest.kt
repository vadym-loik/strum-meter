package com.vloik.strummeter.data.history

import androidx.room.Room
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.vloik.strummeter.data.BatteryReading
import com.vloik.strummeter.data.ChargeStatus
import com.vloik.strummeter.data.PowerSource
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.time.Duration.Companion.days
import kotlin.time.Duration.Companion.minutes

/** Uses a database in memory, so the tests do not change the real history. */
@RunWith(AndroidJUnit4::class)
class HistoryRepositoryTest {

    private lateinit var database: HistoryDatabase
    private lateinit var repository: RoomHistoryRepository

    private val start = 1_800_000_000_000L

    @Before
    fun setUp() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        database = Room.inMemoryDatabaseBuilder(context, HistoryDatabase::class.java).build()
        repository = RoomHistoryRepository(database)
    }

    @After
    fun tearDown() {
        database.close()
    }

    private fun reading(atMs: Long, level: Float = 50f, source: PowerSource = PowerSource.AC) = BatteryReading(
        levelPercent = level,
        currentMa = 2000,
        voltageMv = 4000,
        temperatureC = 30f,
        status = ChargeStatus.CHARGING,
        source = source,
        timestampMs = atMs,
        chargeCounterUah = 2_000_000,
    )

    private fun sessions() = runBlocking { repository.sessions.first() }

    private val twoMinutes = 2.minutes.inWholeMilliseconds

    /** A session with 2 samples, so the list shows it. */
    private suspend fun recordSession(atMs: Long) {
        repository.record(reading(atMs))
        repository.record(reading(atMs + twoMinutes))
    }

    @Test
    fun sessionWithOneSampleIsNotShownYet() = runBlocking {
        repository.record(reading(start))

        assertTrue(sessions().isEmpty())
    }

    @Test
    fun secondSampleShowsTheSession() = runBlocking {
        repository.record(reading(start))
        repository.record(reading(start + twoMinutes))

        assertEquals(start, sessions().single().startMs)
    }

    @Test
    fun readingsWithinTheGapContinueTheSession() = runBlocking {
        repository.record(reading(start, level = 50f))
        repository.record(reading(start + 2.minutes.inWholeMilliseconds, level = 52f))
        repository.record(reading(start + 4.minutes.inWholeMilliseconds, level = 54f))

        val session = sessions().single()
        assertEquals(50f, session.startLevelPercent)
        assertEquals(54f, session.endLevelPercent)
        assertEquals(4.minutes, session.duration)
    }

    @Test
    fun readingAfterTheGapStartsANewSession() = runBlocking {
        recordSession(start)
        recordSession(start + twoMinutes + SESSION_GAP.inWholeMilliseconds + 60_000)

        assertEquals(2, sessions().size)
    }

    @Test
    fun sessionsComeNewestFirst() = runBlocking {
        recordSession(start)
        recordSession(start + 1.days.inWholeMilliseconds)

        val starts = sessions().map { it.startMs }
        assertEquals(listOf(start + 1.days.inWholeMilliseconds, start), starts)
    }

    @Test
    fun readingWithoutAChargerIsNotSaved() = runBlocking {
        repository.record(reading(start, source = PowerSource.NONE))

        assertTrue(sessions().isEmpty())
    }

    @Test
    fun newSessionDeletesTheSessionsOlderThan90Days() = runBlocking {
        recordSession(start)
        recordSession(start + 1.days.inWholeMilliseconds)

        // At day 92, the cutoff is day 2: both sessions are older than 90 days.
        recordSession(start + 92.days.inWholeMilliseconds)

        val starts = sessions().map { it.startMs }
        assertEquals(listOf(start + 92.days.inWholeMilliseconds), starts)
    }

    @Test
    fun sessionDetailHasAllSamplesInOrder() = runBlocking {
        repository.record(reading(start, level = 50f))
        repository.record(reading(start + 2.minutes.inWholeMilliseconds, level = 52f))
        val id = sessions().single().id

        val detail = repository.session(id).first()!!

        assertEquals(listOf(50f, 52f), detail.samples.map { it.levelPercent })
    }

    @Test
    fun unknownSessionGivesNull() = runBlocking {
        assertNull(repository.session(42).first())
    }

    @Test
    fun deleteAllRemovesTheSessionsAndTheirSamples() = runBlocking {
        recordSession(start)
        val id = sessions().single().id

        repository.deleteAll()

        assertTrue(sessions().isEmpty())
        assertNull(repository.session(id).first())
        assertNull(database.historyDao().latestSample())
    }
}
