package com.vloik.strummeter.ui.history

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.vloik.strummeter.R
import com.vloik.strummeter.data.history.HistorySample
import com.vloik.strummeter.data.history.SessionDetail
import com.vloik.strummeter.data.history.summarize
import com.vloik.strummeter.ui.components.NeonCard
import com.vloik.strummeter.ui.components.ScreenHeader
import com.vloik.strummeter.ui.components.StatCard
import com.vloik.strummeter.ui.components.durationText
import com.vloik.strummeter.ui.meter.LiveGraph
import com.vloik.strummeter.ui.theme.FlagTheme
import com.vloik.strummeter.ui.theme.NightBackground
import com.vloik.strummeter.ui.theme.StrumTheme
import com.vloik.strummeter.ui.theme.TextMuted

private val GraphHeight = 160.dp

/** One charging session: the summary and the graphs. [detail] is null until it is loaded. */
@Composable
fun SessionScreen(detail: SessionDetail?, onBack: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(NightBackground)
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        ScreenHeader(stringResource(R.string.session), onBack)
        if (detail != null) SessionContent(detail)
    }
}

@Composable
private fun SessionContent(detail: SessionDetail) {
    val summary = detail.summary
    val flag = StrumTheme.flag
    Text(formatDateTime(summary.startMs), color = flag.accent, style = MaterialTheme.typography.titleMedium)
    CardRow {
        StatCard(stringResource(R.string.duration), durationText(summary.duration), flag.primary, it)
        StatCard(
            stringResource(R.string.level),
            formatLevels(summary.startLevelPercent, summary.endLevelPercent),
            flag.accent,
            it,
        )
    }
    CardRow {
        StatCard(stringResource(R.string.charged), formatChargedMah(summary.chargedMah), flag.accent, it)
        StatCard(stringResource(R.string.max_power), formatPower(summary.maxPowerW), flag.primary, it)
    }
    StatCard(stringResource(R.string.max_temperature), formatTemperature(summary.maxTemperatureC), flag.primary)
    GraphCard(stringResource(R.string.power), detail.samples.map { it.powerW })
    GraphCard(stringResource(R.string.level), detail.samples.map { it.levelPercent })
}

/** Two cards with the same height. [content] gets the modifier for each card. */
@Composable
private fun CardRow(content: @Composable (Modifier) -> Unit) {
    Row(modifier = Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        content(Modifier.weight(1f).fillMaxHeight())
    }
}

/** The samples come about every 2 minutes, so the graph shows one point for each sample. */
@Composable
private fun GraphCard(label: String, values: List<Float>) {
    NeonCard {
        Text(label, color = TextMuted, style = MaterialTheme.typography.labelMedium)
        LiveGraph(
            values = values,
            // LiveGraph needs a capacity of 2 or more.
            capacity = values.size.coerceAtLeast(2),
            modifier = Modifier.fillMaxWidth().height(GraphHeight).padding(top = 12.dp),
        )
    }
}

@Preview
@Composable
private fun SessionScreenPreview() {
    val samples = List(30) { i ->
        HistorySample(
            timestampMs = 1_800_000_000_000 + i * 120_000L,
            levelPercent = 23f + i * 2,
            powerW = if (i < 20) 18f - i * 0.2f else 8f - (i - 20) * 0.5f,
            temperatureC = 30f + i * 0.2f,
            chargeCounterUah = 1_100_000 + i * 75_000,
        )
    }
    StrumTheme(FlagTheme.UKRAINE) {
        SessionScreen(detail = SessionDetail(summarize(1, samples)!!, samples), onBack = {})
    }
}
