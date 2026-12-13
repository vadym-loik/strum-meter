package com.vloik.strummeter.alerts

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.vloik.strummeter.MainActivity
import com.vloik.strummeter.R
import com.vloik.strummeter.data.BatteryReading

private const val TAG = "AlertNotifier"
private const val CHANNEL_ID = "battery_alerts"

/** Shows the alert notifications. Each alert type has its own notification, so a new one replaces the old one. */
class AlertNotifier(private val context: Context) {

    fun show(type: AlertType, reading: BatteryReading) {
        // Lint needs this check in the same function as notify().
        val noPermission = Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        if (noPermission) {
            Log.w(TAG, "No permission to show notifications. The $type alert is lost.")
            return
        }
        createChannel()
        val (title, text) = when (type) {
            AlertType.LEVEL_REACHED ->
                context.getString(R.string.alert_level_title, reading.levelPercent.toInt()) to
                    context.getString(R.string.alert_level_text)
            AlertType.BATTERY_HOT ->
                context.getString(R.string.alert_hot_title, "%.1f °C".format(reading.temperatureC)) to
                    context.getString(R.string.alert_hot_text)
        }
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notifications)
            .setContentTitle(title)
            .setContentText(text)
            .setContentIntent(openAppIntent())
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(type.ordinal + 1, notification)
    }

    /** Android keeps the channel. A second call changes nothing. */
    private fun createChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.alerts_channel),
            NotificationManager.IMPORTANCE_HIGH,
        )
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    private fun openAppIntent(): PendingIntent {
        val intent = Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return PendingIntent.getActivity(context, 0, intent, PendingIntent.FLAG_IMMUTABLE)
    }
}
