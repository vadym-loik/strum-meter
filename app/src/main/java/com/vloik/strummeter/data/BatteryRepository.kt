package com.vloik.strummeter.data

import kotlinx.coroutines.flow.Flow

interface BatteryRepository {
    /** Emits a new reading at each interval, as long as somebody collects. */
    fun readings(intervalMs: Long): Flow<BatteryReading>
}
