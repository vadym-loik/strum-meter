package com.vloik.strummeter.data

import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.BatteryManager
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow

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

        return BatteryReading(
            levelPercent = level * 100f / scale,
            currentMa = normalizeCurrentMa(rawCurrent, isCharging = status == ChargeStatus.CHARGING),
            voltageMv = intent.getIntExtra(BatteryManager.EXTRA_VOLTAGE, 0),
            temperatureC = intent.getIntExtra(BatteryManager.EXTRA_TEMPERATURE, 0) / 10f,
            status = status,
            source = intent.getIntExtra(BatteryManager.EXTRA_PLUGGED, 0).toPowerSource(),
            timestampMs = System.currentTimeMillis(),
        )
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
