package com.vloik.strummeter.data

import kotlinx.coroutines.flow.Flow

interface BatteryHealthRepository {
    /** Emits the battery health at each interval, as long as somebody collects. */
    fun health(intervalMs: Long): Flow<BatteryHealth>
}
