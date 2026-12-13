package com.vloik.strummeter.ui.alerts

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vloik.strummeter.R
import com.vloik.strummeter.data.ALERT_LEVEL_RANGE_PERCENT
import com.vloik.strummeter.data.ALERT_TEMPERATURE_RANGE_C
import com.vloik.strummeter.data.AlertSettings
import com.vloik.strummeter.ui.components.NeonCard
import com.vloik.strummeter.ui.components.ScreenHeader
import com.vloik.strummeter.ui.theme.FlagTheme
import com.vloik.strummeter.ui.theme.NightBackground
import com.vloik.strummeter.ui.theme.StrumTheme
import com.vloik.strummeter.ui.theme.TextMuted
import com.vloik.strummeter.ui.theme.TextPrimary
import kotlin.math.roundToInt

/** The slider for the alert level moves in steps of 5 %. */
private const val LEVEL_STEP_PERCENT = 5

/**
 * The alerts settings. [settings] is null until the saved settings are loaded.
 * [showNotificationsOff] shows a message with a button to the system settings.
 */
@Composable
fun AlertsScreen(
    settings: AlertSettings?,
    showNotificationsOff: Boolean,
    onSettingsChange: (AlertSettings) -> Unit,
    onOpenNotificationSettings: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NightBackground)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        ScreenHeader(stringResource(R.string.alerts), onBack)
        if (settings == null) return@Column

        EnableCard(settings.enabled, onEnabledChange = { onSettingsChange(settings.copy(enabled = it)) })
        if (showNotificationsOff) NotificationsOffCard(onOpenNotificationSettings)
        LimitCard(
            label = { stringResource(R.string.alert_level_setting, it) },
            value = settings.levelPercent,
            range = ALERT_LEVEL_RANGE_PERCENT,
            step = LEVEL_STEP_PERCENT,
            enabled = settings.enabled,
            onValueChange = { onSettingsChange(settings.copy(levelPercent = it)) },
        )
        LimitCard(
            label = { stringResource(R.string.alert_temperature_setting, it) },
            value = settings.temperatureC,
            range = ALERT_TEMPERATURE_RANGE_C,
            step = 1,
            enabled = settings.enabled,
            onValueChange = { onSettingsChange(settings.copy(temperatureC = it)) },
        )
        Text(stringResource(R.string.alerts_note), color = TextMuted, style = MaterialTheme.typography.bodySmall)
    }
}

@Composable
private fun EnableCard(enabled: Boolean, onEnabledChange: (Boolean) -> Unit) {
    NeonCard(accent = StrumTheme.flag.accent) {
        // The whole row reacts to a tap, not only the small switch.
        Row(
            modifier = Modifier.toggleable(value = enabled, role = Role.Switch, onValueChange = onEnabledChange),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = stringResource(R.string.alerts_enable),
                color = TextPrimary,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.weight(1f),
            )
            Switch(checked = enabled, onCheckedChange = null)
        }
    }
}

@Composable
private fun NotificationsOffCard(onOpenNotificationSettings: () -> Unit) {
    NeonCard(accent = MaterialTheme.colorScheme.error) {
        Text(stringResource(R.string.notifications_off), color = MaterialTheme.colorScheme.error)
        TextButton(onClick = onOpenNotificationSettings, modifier = Modifier.align(Alignment.End)) {
            Text(stringResource(R.string.open_settings), color = StrumTheme.flag.primary)
        }
    }
}

/**
 * A slider for a whole number. The slider value changes while the user drags it,
 * but [onValueChange] comes only at the end, so the app saves the value only one time.
 */
@Composable
private fun LimitCard(
    label: @Composable (Int) -> String,
    value: Int,
    range: IntRange,
    step: Int,
    enabled: Boolean,
    onValueChange: (Int) -> Unit,
) {
    var sliderValue by remember(value) { mutableFloatStateOf(value.toFloat()) }
    NeonCard {
        Text(label(sliderValue.roundToInt()), color = if (enabled) StrumTheme.flag.accent else TextMuted)
        Slider(
            value = sliderValue,
            onValueChange = { sliderValue = it },
            onValueChangeFinished = { onValueChange(sliderValue.roundToInt()) },
            valueRange = range.first.toFloat()..range.last.toFloat(),
            // "steps" counts only the stops between the two ends.
            steps = (range.last - range.first) / step - 1,
            enabled = enabled,
        )
    }
}

@Preview
@Composable
private fun AlertsScreenPreview() {
    StrumTheme(FlagTheme.UKRAINE) {
        AlertsScreen(
            settings = AlertSettings(enabled = true),
            showNotificationsOff = true,
            onSettingsChange = {},
            onOpenNotificationSettings = {},
            onBack = {},
        )
    }
}
