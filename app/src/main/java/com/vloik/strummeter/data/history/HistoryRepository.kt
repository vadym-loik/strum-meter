package com.vloik.strummeter.data.history

import androidx.room.withTransaction
import com.vloik.strummeter.data.BatteryReading
import com.vloik.strummeter.data.PowerSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

interface HistoryRepository {
    /** All sessions with at least [MIN_SAMPLES_TO_SHOW] samples, the newest first. */
    val sessions: Flow<List<SessionSummary>>

    /** Null if there is no session with this ID. */
    fun session(id: Long): Flow<SessionDetail?>

    /** Saves the reading as a sample of the current session, or starts a new session. Ignores readings without a charger. */
    suspend fun record(reading: BatteryReading)

    suspend fun deleteAll()
}

class RoomHistoryRepository(private val database: HistoryDatabase) : HistoryRepository {

    private val dao = database.historyDao()

    override val sessions: Flow<List<SessionSummary>> = dao.sessionsWithSamples().map { list ->
        list.mapNotNull { it.toDetail() }
            .filter { it.samples.size >= MIN_SAMPLES_TO_SHOW }
            .map { it.summary }
    }

    override fun session(id: Long): Flow<SessionDetail?> = dao.sessionWithSamples(id).map { it?.toDetail() }

    override suspend fun record(reading: BatteryReading) {
        if (reading.source == PowerSource.NONE) return
        database.withTransaction {
            val last = dao.latestSample()
            val sessionId = if (last != null && continuesSession(last.timestampMs, reading.timestampMs)) {
                last.sessionId
            } else {
                // A good moment to delete old sessions: it happens only one time for each session.
                dao.deleteSessionsBefore(retentionCutoffMs(reading.timestampMs))
                dao.insertSession(SessionEntity(startMs = reading.timestampMs))
            }
            dao.insertSample(reading.toSample(sessionId))
        }
    }

    override suspend fun deleteAll() = dao.deleteAll()
}

private fun BatteryReading.toSample(sessionId: Long) = SampleEntity(
    sessionId = sessionId,
    timestampMs = timestampMs,
    levelPercent = levelPercent,
    powerW = powerW,
    temperatureC = temperatureC,
    chargeCounterUah = chargeCounterUah,
)

private fun SessionWithSamples.toDetail(): SessionDetail? {
    val samples = samples
        .map { HistorySample(it.timestampMs, it.levelPercent, it.powerW, it.temperatureC, it.chargeCounterUah) }
        .sortedBy { it.timestampMs }
    val summary = summarize(session.id, samples) ?: return null
    return SessionDetail(summary, samples)
}
