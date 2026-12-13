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
class AndroidBatteryRepository(private val context: Context) : BatteryRepository {

    private val batteryManager = context.getSystemService(BatteryManager::class.java)

    override fun readings(intervalMs: Long): Flow<BatteryReading> = flow {
        while (true) {
            emit(readNow())
            delay(intervalMs)
        }
    }

    private fun readNow(): BatteryReading {
        val intent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
            ?: error("The system did not return the battery state")

        val status = intent.getIntExtra(BatteryManager.EXTRA_STATUS, -1).toChargeStatus()
        val level = intent.getIntExtra(BatteryManager.EXTRA_LEVEL, 0)
        val scale = intent.getIntExtra(BatteryManager.EXTRA_SCALE, 100)
        val rawCurrent = batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CURRENT_NOW)
        // Phones that do not support the property give 0 or Int.MIN_VALUE.
        val chargeCounter = batteryManager.getIntProperty(BatteryManager.BATTERY_PROPERTY_CHARGE_COUNTER)

        return BatteryReading(
            levelPercent = level * 100f / scale,
            currentMa = normalizeCurrentMa(rawCurrent, isCharging = status == ChargeStatus.CHARGING),
            voltageMv = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0),
            temperatureC = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) / 10f,
            status = status,
            source = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0).toPowerSource(),
            timestampMs = System.currentTimeMillis(),
            chargeCounterUah = chargeCounter.takeIf { it > 0 },
            systemTimeToFull = systemTimeToFull(),
        )
    }

    /** Android 9+ can estimate the time to 100 %. It gives -1 when it has no estimate. */
    private fun systemTimeToFull(): Duration? {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.P) return null
        return batteryManager.computeChargeTimeRemaining().takeIf { it > 0 }?.milliseconds
    }
}

private fun Int.toChargeStatus(): ChargeStatus = when (this) {
    BatteryManager.BATTERY_STATUS_CHARGING -> ChargeStatus.CHARGING
    BatteryManager.BATTERY_STATUS_DISCHARGING -> ChargeStatus.DISCHARGING
    BatteryManager.BATTERY_STATUS_FULL -> ChargeStatus.FULL
    BatteryManager.BATTERY_STATUS_NOT_CHARGING -> ChargeStatus.NOT_CHARGING
    else -> ChargeStatus.UNKNOWN
}

private fun Int.toPowerSource(): PowerSource = when (this) {
    BatteryManager.BATTERY_PLUGGED_AC -> PowerSource.AC
    BatteryManager.BATTERY_PLUGGED_USB -> PowerSource.USB
    BatteryManager.BATTERY_PLUGGED_WIRELESS -> PowerSource.WIRELESS
    BatteryManager.BATTERY_PLUGGED_DOCK -> PowerSource.DOCK
    else -> PowerSource.NONE
}
