package com.vloik.strummeter.data

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import android.os.Build
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds

/** Reads the battery from the sticky ACTION_BATTERY_CHANGED intent and from BatteryManager. */
class AndroidBatteryRepository(private val context: Context) : BatteryRepository, BatteryHealthRepository {

    private val batteryManager = context.getSystemService(BatteryManager::class.java)

    override fun readings(intervalMs: Long): Flow<BatteryReading> = repeatEvery(intervalMs) { readNow() }

    override fun health(intervalMs: Long): Flow<BatteryHealth> = repeatEvery(intervalMs) { readHealthNow() }

    private fun <T> repeatEvery(intervalMs: Long, read: () -> T): Flow<T> = flow {
        while (true) {
            emit(read())
            delay(intervalMs)
        }
    }

    private fun batteryIntent(): Intent =
        context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            ?: error("The system did not return the battery state")

    private fun readNow(): BatteryReading {
        val intent = batteryIntent()
        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1).toChargeStatus()
        val rawCurrent = batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)

        return BatteryReading(
            levelPercent = intent.levelPercent(),
            currentMa = normalizeCurrentMa(rawCurrent, isCharging = status == ChargeStatus.CHARGING),
            voltageMv = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0),
            temperatureC = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) / 10f,
            status = status,
            source = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0).toPowerSource(),
            timestampMs = System.currentTimeMillis(),
            chargeCounterUah = chargeCounterUah(),
            systemTimeToFull = systemTimeToFull(),
        )
    }

    private fun readHealthNow(): BatteryHealth {
        val intent = batteryIntent()
        return BatteryHealth(
            status = intent.getIntExtra(BatteryManager.EXTRA_HEALTH, -1).toHealthStatus(),
            technology = intent.getStringExtra(BatteryManager.EXTRA_TECHNOLOGY)?.takeIf { it.isNotBlank() },
            cycleCount = cycleCount(intent),
            estimatedCapacityMah = estimateFullCapacityMah(chargeCounterUah(), intent.levelPercent()),
        )
    }

    /** Phones that do not support the property give 0 or Int.MIN_VALUE. */
    private fun chargeCounterUah(): Int? =
        batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER).takeIf { it > 0 }

    /** Android 9+ can estimate the time to 100 %. It gives -1 when it has no estimate. */
    private fun systemTimeToFull(): Duration? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return null
        return batteryManager.computeChargeTimeRemaining().takeIf { it > 0 }?.milliseconds
    }

    /** Android 14+ reports the charge cycles. */
    private fun cycleCount(intent: Intent): Int? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.UPSIDE_DOWN_CAKE) return null
        return intent.getIntExtra(BatteryManager.EXTRA_CYCLE_COUNT, -1).takeIf { it >= 0 }
    }
}

private fun Intent.levelPercent(): Float {
    val level = getIntExtra(BatteryManager.EXTRA_LEVEL, 0)
    val scale = getIntExtra(BatteryManager.EXTRA_SCALE, 100)
    return level * 100f / scale
}

private fun Int.toChargeStatus(): ChargeStatus = when (this) {
    BatteryManager.BATTERY_STATUS_CHARGING -> ChargeStatus.CHARGING
    BatteryManager.BATTERY_STATUS_DISCHARGING -> ChargeStatus.DISCHARGING
    BatteryManager.BATTERY_STATUS_FULL -> ChargeStatus.FULL
    BatteryManager.BATTERY_STATUS_NOT_CHARGING -> ChargeStatus.NOT_CHARGING
    else -> ChargeStatus.UNKNOWN
}

private fun Int.toHealthStatus(): HealthStatus = when (this) {
    BatteryManager.BATTERY_HEALTH_GOOD -> HealthStatus.GOOD
    BatteryManager.BATTERY_HEALTH_OVERHEAT -> HealthStatus.OVERHEAT
    BatteryManager.BATTERY_HEALTH_COLD -> HealthStatus.COLD
    BatteryManager.BATTERY_HEALTH_DEAD -> HealthStatus.DEAD
    BatteryManager.BATTERY_HEALTH_OVER_VOLTAGE -> HealthStatus.OVER_VOLTAGE
    BatteryManager.BATTERY_HEALTH_UNSPECIFIED_FAILURE -> HealthStatus.FAILURE
    else -> HealthStatus.UNKNOWN
}

private fun Int.toPowerSource(): PowerSource = when (this) {
    BatteryManager.BATTERY_PLUGGED_AC -> PowerSource.AC
    BatteryManager.BATTERY_PLUGGED_USB -> PowerSource.USB
    BatteryManager.BATTERY_PLUGGED_WIRELESS -> PowerSource.WIRELESS
    BatteryManager.BATTERY_PLUGGED_DOCK -> PowerSource.DOCK
    else -> PowerSource.NONE
}
