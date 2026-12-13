package com.vloik.strummeter.data.history

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Transaction
import androidx.room.Embedded
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val startMs: Long,
)

/** One point of a session. Deleting a session also deletes its samples. */
@Entity(
    tableName = "samples",
    foreignKeys = [
        ForeignKey(
            entity = SessionEntity::class,
            parentColumns = ["id"],
            childColumns = ["sessionId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [Index("sessionId"), Index("timestampMs")],
)
data class SampleEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val sessionId: Long,
    val timestampMs: Long,
    val levelPercent: Float,
    val powerW: Float,
    val temperatureC: Float,
    val chargeCounterUah: Int?,
)

data class SessionWithSamples(
    @Embedded val session: SessionEntity,
    @Relation(parentColumn = "id", entityColumn = "sessionId")
    val samples: List<SampleEntity>,
)

@Dao
interface HistoryDao {
    @Insert
    suspend fun insertSession(session: SessionEntity): Long

    @Insert
    suspend fun insertSample(sample: SampleEntity)

    @Query("SELECT * FROM samples ORDER BY timestampMs DESC LIMIT 1")
    suspend fun latestSample(): SampleEntity?

    @Transaction
    @Query("SELECT * FROM sessions ORDER BY startMs DESC")
    fun sessionsWithSamples(): Flow<List<SessionWithSamples>>

    @Transaction
    @Query("SELECT * FROM sessions WHERE id = :id")
    fun sessionWithSamples(id: Long): Flow<SessionWithSamples?>

    @Query("DELETE FROM sessions WHERE startMs < :cutoffMs")
    suspend fun deleteSessionsBefore(cutoffMs: Long)

    @Query("DELETE FROM sessions")
    suspend fun deleteAll()
}

@Database(entities = [SessionEntity::class, SampleEntity::class], version = 1)
abstract class HistoryDatabase : RoomDatabase() {
    abstract fun historyDao(): HistoryDao

    companion object {
        @Volatile
        private var instance: HistoryDatabase? = null

        /**
         * One database for the whole process. The screens and the background check must share it:
         * with two instances, a screen does not see the samples that the background check adds.
         */
        fun get(context: Context): HistoryDatabase = instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(context.applicationContext, HistoryDatabase::class.java, "history.db")
                .build()
                .also { instance = it }
        }
    }
}
