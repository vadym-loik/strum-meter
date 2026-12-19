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
import com.vloik.strummeter.ui.components.GraphPoint
import com.vloik.strummeter.ui.components.NeonCard
import com.vloik.strummeter.ui.components.NeonGraph
import com.vloik.strummeter.ui.components.axisTicks
import com.vloik.strummeter.ui.components.formatAxisValue
import com.vloik.strummeter.ui.components.niceAxisMax
import com.vloik.strummeter.ui.components.timedPoints
import com.vloik.strummeter.ui.components.ScreenHeader
import com.vloik.strummeter.ui.components.StatCard
import com.vloik.strummeter.ui.components.durationText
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
    val times = detail.samples.map { it.timestampMs }
    val powerMax = niceAxisMax(summary.maxPowerW)
    GraphCard(
        label = stringResource(R.string.power),
        points = timedPoints(times, detail.samples.map { it.powerW }),
        yMax = powerMax,
        yLabels = axisTicks(powerMax).map { formatAxisValue(it, "W") },
        xLabels = timeLabels(summary.startMs, summary.endMs),
    )
    // The level always uses the full scale, so the graph shows the real level, not only its change.
    GraphCard(
        label = stringResource(R.string.level),
        points = timedPoints(times, detail.samples.map { it.levelPercent }),
        yMax = 100f,
        yLabels = axisTicks(100f).map { formatAxisValue(it, "%") },
        xLabels = timeLabels(summary.startMs, summary.endMs),
    )
}

/** Two cards with the same height. [content] gets the modifier for each card. */
@Composable
private fun CardRow(content: @Composable (Modifier) -> Unit) {
    Row(modifier = Modifier.height(IntrinsicSize.Min), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        content(Modifier.weight(1f).fillMaxHeight())
    }
}

/**
 * The start, the middle, and the end of the session, as clock times.
 * A short session can give the same time two times, for example "7:51" in the middle and at the end.
 * Then only the different times stay, so the graph shows the start and the end.
 */
private fun timeLabels(startMs: Long, endMs: Long): List<String> =
    listOf(startMs, (startMs + endMs) / 2, endMs).map(::formatTime).distinct()

/** The points are at their real time, so the time labels below the graph are correct. */
@Composable
private fun GraphCard(label: String, points: List<GraphPoint>, yMax: Float, yLabels: List<String>, xLabels: List<String>) {
    NeonCard {
        Text(label, color = TextMuted, style = MaterialTheme.typography.labelMedium)
        NeonGraph(
            points = points,
            yMax = yMax,
            yLabels = yLabels,
            xLabels = xLabels,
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
