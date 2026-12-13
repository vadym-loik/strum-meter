package com.vloik.strummeter.ui.alerts

import android.Manifest
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.NotificationManagerCompat
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle

/**
 * Connects the alerts section to the ViewModel and to the notification permission.
 * On Android 13+, the app asks for the permission when the user turns on the alerts.
 * Shows nothing until the saved settings are loaded.
 */
@Composable
fun AlertsRoute(viewModel: AlertsViewModel) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var notificationsAllowed by remember { mutableStateOf(notificationsAllowed(context)) }
    var permissionRefused by remember { mutableStateOf(false) }

    // The user can change the permission in the system settings and then come back.
    LifecycleResumeEffect(Unit) {
        notificationsAllowed = notificationsAllowed(context)
        onPauseOrDispose {}
    }

    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        notificationsAllowed = granted
        permissionRefused = !granted
        // Turn on the alerts only after the user allows the notifications.
        if (granted) settings?.let { viewModel.save(it.copy(enabled = true)) }
    }

    val loaded = settings ?: return
    AlertsSection(
        settings = loaded,
        // Before the first request, the permission is also missing. Then the message would only confuse.
        showNotificationsOff = !notificationsAllowed && (loaded.enabled || permissionRefused),
        onSettingsChange = { newSettings ->
            val turnsOn = newSettings.enabled && !loaded.enabled
            if (turnsOn && !notificationsAllowed && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
            } else {
                viewModel.save(newSettings)
            }
        },
        onOpenNotificationSettings = { context.startActivity(notificationSettingsIntent(context)) },
    )
}

private fun notificationsAllowed(context: Context): Boolean =
    NotificationManagerCompat.from(context).areNotificationsEnabled()

private fun notificationSettingsIntent(context: Context): Intent =
    Intent(Settings.ACTION_APP_NOTIFICATION_SETTINGS).putExtra(Settings.EXTRA_APP_PACKAGE, context.packageName)
