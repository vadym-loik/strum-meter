package com.vloik.strummeter.ui.history

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vloik.strummeter.R
import com.vloik.strummeter.data.history.HISTORY_RETENTION
import com.vloik.strummeter.data.history.SessionSummary
import com.vloik.strummeter.monitor.HISTORY_SAMPLE_INTERVAL
import com.vloik.strummeter.ui.components.NeonCard
import com.vloik.strummeter.ui.components.ScreenHeader
import com.vloik.strummeter.ui.components.SwitchCard
import com.vloik.strummeter.ui.components.durationText
import com.vloik.strummeter.ui.theme.FlagTheme
import com.vloik.strummeter.ui.theme.NightBackground
import com.vloik.strummeter.ui.theme.NightSurface
import com.vloik.strummeter.ui.theme.StrumTheme
import com.vloik.strummeter.ui.theme.TextMuted
import com.vloik.strummeter.ui.theme.TextPrimary

/** The list of charging sessions. [onDeleteAll] comes only after the user confirms. */
@Composable
fun HistoryScreen(
    state: HistoryUiState,
    onSessionClick: (Long) -> Unit,
    onEnabledChange: (Boolean) -> Unit,
    onDeleteAll: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    var confirmDelete by rememberSaveable { mutableStateOf(false) }
    val sessions = state.sessions

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(NightBackground)
            .safeDrawingPadding(),
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        item { ScreenHeader(stringResource(R.string.history), onBack) }
        item { SwitchCard(stringResource(R.string.record_history), state.enabled, onEnabledChange) }
        when {
            sessions == null -> Unit
            sessions.isEmpty() -> item { Text(stringResource(R.string.no_sessions), color = TextMuted) }
            else -> items(sessions, key = { it.id }) { SessionRow(it, onClick = { onSessionClick(it.id) }) }
        }
        item {
            val minutes = HISTORY_SAMPLE_INTERVAL.inWholeMinutes.toInt()
            val days = HISTORY_RETENTION.inWholeDays.toInt()
            Text(
                text = pluralStringResource(R.plurals.history_interval, minutes, minutes) + " " +
                    pluralStringResource(R.plurals.history_retention, days, days),
                color = TextMuted,
                style = MaterialTheme.typography.bodySmall,
            )
        }
        if (!sessions.isNullOrEmpty()) {
            item {
                TextButton(onClick = { confirmDelete = true }) {
                    Text(stringResource(R.string.delete_history), color = MaterialTheme.colorScheme.error)
                }
            }
        }
    }

    if (confirmDelete) {
        DeleteHistoryDialog(
            onConfirm = {
                confirmDelete = false
                onDeleteAll()
            },
            onDismiss = { confirmDelete = false },
        )
    }
}

@Composable
private fun SessionRow(session: SessionSummary, onClick: () -> Unit) {
    NeonCard(onClick = onClick) {
        Text(formatDateTime(session.startMs), color = StrumTheme.flag.accent, fontWeight = FontWeight.Bold)
        Text(
            "${formatLevels(session.startLevelPercent, session.endLevelPercent)}  ·  ${durationText(session.duration)}",
            color = TextPrimary,
        )
        Text(
            "${formatChargedMah(session.chargedMah)}  ·  ${stringResource(R.string.max_value, formatPower(session.maxPowerW))}",
            color = TextMuted,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun DeleteHistoryDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = NightSurface,
        title = { Text(stringResource(R.string.delete_history_question), color = StrumTheme.flag.accent) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(stringResource(R.string.delete), color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(stringResource(R.string.cancel), color = StrumTheme.flag.primary) }
        },
    )
}

@Preview
@Composable
private fun HistoryScreenPreview() {
    val hour = 3_600_000L
    StrumTheme(FlagTheme.UKRAINE) {
        HistoryScreen(
            state = HistoryUiState(
                sessions = listOf(
                    SessionSummary(2, 1_800_000_000_000, 1_800_000_000_000 + hour, 23f, 80f, 2150, 18.4f, 36.1f),
                    SessionSummary(1, 1_799_900_000_000, 1_799_900_000_000 + 3 * hour, 41f, 100f, null, 7.5f, 31.0f),
                ),
            ),
            onSessionClick = {},
            onEnabledChange = {},
            onDeleteAll = {},
            onBack = {},
        )
    }
}
