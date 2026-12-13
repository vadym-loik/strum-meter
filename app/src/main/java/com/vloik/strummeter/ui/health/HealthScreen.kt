package com.vloik.strummeter.ui.health

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vloik.strummeter.R
import com.vloik.strummeter.data.BatteryHealth
import com.vloik.strummeter.data.HealthStatus
import com.vloik.strummeter.data.MIN_LEVEL_FOR_CAPACITY
import com.vloik.strummeter.ui.components.NO_VALUE
import com.vloik.strummeter.ui.components.NeonCard
import com.vloik.strummeter.ui.components.ScreenHeader
import com.vloik.strummeter.ui.components.StatCard
import com.vloik.strummeter.ui.theme.FlagTheme
import com.vloik.strummeter.ui.theme.NightBackground
import com.vloik.strummeter.ui.theme.StrumTheme
import com.vloik.strummeter.ui.theme.TextMuted

/** The battery health screen. [onSaveDesignCapacity] gets null when the user removes the value. */
@Composable
fun HealthScreen(
    state: HealthUiState,
    onBack: () -> Unit,
    onSaveDesignCapacity: (Int?) -> Unit,
    modifier: Modifier = Modifier,
) {
    var showDialog by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NightBackground)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        ScreenHeader(stringResource(R.string.battery_health), onBack)
        val health = state.health
        if (health == null) {
            Text(stringResource(R.string.waiting_for_data), color = TextMuted)
        } else {
            HealthContent(health, state, onEditDesignCapacity = { showDialog = true })
        }
    }

    if (showDialog) {
        DesignCapacityDialog(
            initialMah = state.designCapacityMah,
            onSave = {
                showDialog = false
                onSaveDesignCapacity(it)
            },
            onDismiss = { showDialog = false },
        )
    }
}

@Composable
private fun HealthContent(health: BatteryHealth, state: HealthUiState, onEditDesignCapacity: () -> Unit) {
    val flag = StrumTheme.flag
    HealthPercentCard(state.healthPercent, hasDesignCapacity = state.designCapacityMah != null, onEditDesignCapacity)
    // The same height for both cards in a row, also when one card has a button.
    Row(modifier = Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        val cardModifier = Modifier.weight(1f).fillMaxHeight()
        StatCard(stringResource(R.string.estimated_capacity), mahText(health.estimatedCapacityMah), flag.primary, cardModifier)
        DesignCapacityCard(state.designCapacityMah, onEditDesignCapacity, cardModifier)
    }
    Row(modifier = Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        val cardModifier = Modifier.weight(1f).fillMaxHeight()
        StatCard(stringResource(R.string.health_status), stringResource(health.status.labelRes()), flag.accent, cardModifier)
        StatCard(stringResource(R.string.charge_cycles), health.cycleCount?.toString() ?: NO_VALUE, flag.primary, cardModifier)
    }
    StatCard(stringResource(R.string.technology), health.technology ?: NO_VALUE, flag.accent)
    Text(stringResource(R.string.capacity_note, MIN_LEVEL_FOR_CAPACITY), color = TextMuted, style = MaterialTheme.typography.bodySmall)
}

/**
 * Without a design capacity, the card tells the user what to do, and a tap opens the dialog.
 * With a design capacity but no estimate (level below 20 %), the card shows a dash.
 */
@Composable
private fun HealthPercentCard(healthPercent: Int?, hasDesignCapacity: Boolean, onEditDesignCapacity: () -> Unit) {
    val accent = StrumTheme.flag.accent
    val label = stringResource(R.string.health_percent)
    if (hasDesignCapacity) {
        StatCard(label, healthPercent?.let { "$it %" } ?: NO_VALUE, accent)
        return
    }
    NeonCard(accent = accent, onClick = onEditDesignCapacity) {
        Text(label, color = TextMuted, style = MaterialTheme.typography.labelMedium)
        Text(
            text = stringResource(R.string.enter_design_capacity),
            color = accent,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(top = 4.dp),
        )
    }
}

@Composable
private fun DesignCapacityCard(designCapacityMah: Int?, onEdit: () -> Unit, modifier: Modifier = Modifier) {
    val accent = StrumTheme.flag.accent
    NeonCard(accent = accent, modifier = modifier) {
        Text(stringResource(R.string.design_capacity), color = TextMuted, style = MaterialTheme.typography.labelMedium)
        Text(mahText(designCapacityMah), color = accent, fontSize = 24.sp, fontWeight = FontWeight.Bold)
        TextButton(onClick = onEdit, modifier = Modifier.align(Alignment.End)) {
            Text(stringResource(R.string.edit), color = StrumTheme.flag.primary)
        }
    }
}

private fun mahText(mah: Int?): String = mah?.let { "$it mAh" } ?: NO_VALUE

@StringRes
private fun HealthStatus.labelRes(): Int = when (this) {
    HealthStatus.GOOD -> R.string.health_good
    HealthStatus.OVERHEAT -> R.string.health_overheat
    HealthStatus.COLD -> R.string.health_cold
    HealthStatus.DEAD -> R.string.health_dead
    HealthStatus.OVER_VOLTAGE -> R.string.health_over_voltage
    HealthStatus.FAILURE -> R.string.health_failure
    HealthStatus.UNKNOWN -> R.string.status_unknown
}

@Preview
@Composable
private fun HealthScreenPreview() {
    StrumTheme(FlagTheme.UKRAINE) {
        HealthScreen(
            state = HealthUiState(
                health = BatteryHealth(
                    status = HealthStatus.GOOD,
                    technology = "Li-ion",
                    cycleCount = 312,
                    estimatedCapacityMah = 4620,
                ),
                designCapacityMah = 5000,
            ),
            onBack = {},
            onSaveDesignCapacity = {},
        )
    }
}
