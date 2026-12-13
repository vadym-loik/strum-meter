package com.vloik.strummeter.ui.meter

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vloik.strummeter.R
import com.vloik.strummeter.data.BatteryReading
import com.vloik.strummeter.data.ChargeStatus
import com.vloik.strummeter.data.ChargeTimes
import com.vloik.strummeter.data.PowerSource
import com.vloik.strummeter.ui.theme.FlagTheme
import com.vloik.strummeter.ui.theme.NightBackground
import com.vloik.strummeter.ui.theme.NightSurface
import com.vloik.strummeter.ui.theme.StrumTheme
import com.vloik.strummeter.ui.theme.TextMuted
import kotlin.time.Duration.Companion.minutes

/** Most phones charge below this power. The gauge is full at this value. */
private const val GAUGE_MAX_WATTS = 100f

private val CardShape = RoundedCornerShape(20.dp)

/** Height of the graph card in the one-column layout. */
private val GraphCardHeight = 200.dp

/**
 * The main screen. A tall screen shows one column that scrolls.
 * A wide screen (landscape) shows two columns that fit the screen without scrolling.
 */
@Composable
fun MeterScreen(
    state: MeterUiState,
    onLanguageClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(NightBackground)
            .safeDrawingPadding(),
    ) {
        val reading = state.latest
        when {
            reading == null -> WaitingLayout(onLanguageClick)
            maxWidth > maxHeight -> TwoColumnLayout(reading, state.chargeTimes, state.powerHistory, onLanguageClick)
            else -> OneColumnLayout(reading, state.chargeTimes, state.powerHistory, onLanguageClick)
        }
    }
}

@Composable
private fun WaitingLayout(onLanguageClick: () -> Unit) {
    Column(
        modifier = Modifier.padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Header(onLanguageClick)
        Text(stringResource(R.string.waiting_for_data), color = TextMuted)
    }
}

@Composable
private fun OneColumnLayout(
    reading: BatteryReading,
    chargeTimes: ChargeTimes,
    powerHistory: List<Float>,
    onLanguageClick: () -> Unit,
) {
    Column(
        modifier = Modifier
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Header(onLanguageClick)
        StatusChip(reading.status, reading.source)
        PowerGauge(reading, Modifier.fillMaxWidth(0.85f))
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            TimeToEightyCard(chargeTimes, Modifier.weight(1f))
            TimeToFullCard(chargeTimes, Modifier.weight(1f))
        }
        StatGrid(reading)
        PowerGraphCard(powerHistory, Modifier.height(GraphCardHeight))
    }
}

@Composable
private fun TwoColumnLayout(
    reading: BatteryReading,
    chargeTimes: ChargeTimes,
    powerHistory: List<Float>,
    onLanguageClick: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        Column(
            modifier = Modifier.weight(1f).fillMaxHeight(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Header(onLanguageClick)
            StatusChip(reading.status, reading.source)
            Row(
                modifier = Modifier.weight(1f).fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                // The gauge is square. The box lets it use the free width or height, whichever is smaller.
                Box(modifier = Modifier.weight(1.2f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                    PowerGauge(reading)
                }
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    TimeToEightyCard(chargeTimes)
                    TimeToFullCard(chargeTimes)
                }
            }
        }
        Column(
            modifier = Modifier.weight(1f).fillMaxHeight(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StatGrid(reading)
            PowerGraphCard(powerHistory, Modifier.weight(1f))
        }
    }
}

@Composable
private fun TimeToEightyCard(chargeTimes: ChargeTimes, modifier: Modifier = Modifier) {
    StatCard(
        label = stringResource(R.string.time_to_level, 80),
        value = durationText(chargeTimes.toEightyPercent),
        accent = StrumTheme.flag.primary,
        modifier = modifier,
    )
}

@Composable
private fun TimeToFullCard(chargeTimes: ChargeTimes, modifier: Modifier = Modifier) {
    StatCard(
        label = stringResource(R.string.time_to_level, 100),
        value = durationText(chargeTimes.toFull),
        accent = StrumTheme.flag.accent,
        modifier = modifier,
    )
}

@Composable
private fun PowerGauge(reading: BatteryReading, modifier: Modifier = Modifier) {
    NeonGauge(
        value = reading.powerW,
        maxValue = GAUGE_MAX_WATTS,
        label = stringResource(R.string.power),
        unit = "W",
        modifier = modifier,
    )
}

/** The graph fills the card, so [modifier] must give the card a height. */
@Composable
private fun PowerGraphCard(powerHistory: List<Float>, modifier: Modifier) {
    NeonCard(modifier = modifier) {
        Text(stringResource(R.string.power_last_minute), color = TextMuted, style = MaterialTheme.typography.labelMedium)
        LiveGraph(
            values = powerHistory,
            capacity = HISTORY_SIZE,
            modifier = Modifier.fillMaxSize().padding(top = 12.dp),
        )
    }
}

@Composable
private fun Header(onLanguageClick: () -> Unit) {
    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        Title()
        IconButton(onClick = onLanguageClick, modifier = Modifier.align(Alignment.CenterEnd)) {
            Icon(
                painter = painterResource(R.drawable.ic_language),
                contentDescription = stringResource(R.string.language),
                tint = StrumTheme.flag.primary,
            )
        }
    }
}

@Composable
private fun Title() {
    Text(
        text = "STRUM METER",
        fontSize = 22.sp,
        fontWeight = FontWeight.Black,
        letterSpacing = 6.sp,
        style = MaterialTheme.typography.titleLarge.copy(
            brush = Brush.horizontalGradient(StrumTheme.flag.gradient),
        ),
    )
}

@Composable
private fun StatusChip(status: ChargeStatus, source: PowerSource) {
    val flag = StrumTheme.flag
    val color = if (status == ChargeStatus.CHARGING) flag.accent else flag.primary
    val text = buildString {
        append(stringResource(status.labelRes()))
        if (source != PowerSource.NONE) append(" · ").append(stringResource(source.labelRes()))
    }
    Text(
        text = text.uppercase(),
        color = color,
        fontWeight = FontWeight.Bold,
        letterSpacing = 2.sp,
        modifier = Modifier
            .border(1.dp, color, RoundedCornerShape(50))
            .background(color.copy(alpha = 0.1f), RoundedCornerShape(50))
            .padding(horizontal = 16.dp, vertical = 6.dp),
    )
}

@Composable
private fun StatGrid(reading: BatteryReading) {
    val flag = StrumTheme.flag
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(stringResource(R.string.current), formatCurrentMa(reading.currentMa), flag.accent, Modifier.weight(1f))
            StatCard(stringResource(R.string.voltage), "%.2f V".format(reading.voltageMv / 1000f), flag.primary, Modifier.weight(1f))
        }
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            StatCard(stringResource(R.string.temperature), "%.1f °C".format(reading.temperatureC), flag.primary, Modifier.weight(1f))
            StatCard(stringResource(R.string.level), "%.0f %%".format(reading.levelPercent), flag.accent, Modifier.weight(1f))
        }
    }
}

@Composable
private fun StatCard(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    NeonCard(accent = accent, modifier = modifier) {
        Text(label, color = TextMuted, style = MaterialTheme.typography.labelMedium)
        Text(value, color = accent, fontSize = 24.sp, fontWeight = FontWeight.Bold)
    }
}

@Composable
private fun NeonCard(
    modifier: Modifier = Modifier,
    accent: Color = StrumTheme.flag.primary,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(NightSurface, CardShape)
            .border(1.dp, accent.copy(alpha = 0.4f), CardShape)
            .padding(16.dp),
    ) {
        content()
    }
}

@StringRes
private fun ChargeStatus.labelRes(): Int = when (this) {
    ChargeStatus.CHARGING -> R.string.status_charging
    ChargeStatus.DISCHARGING -> R.string.status_discharging
    ChargeStatus.FULL -> R.string.status_full
    ChargeStatus.NOT_CHARGING -> R.string.status_not_charging
    ChargeStatus.UNKNOWN -> R.string.status_unknown
}

@StringRes
private fun PowerSource.labelRes(): Int = when (this) {
    PowerSource.AC -> R.string.source_ac
    PowerSource.USB -> R.string.source_usb
    PowerSource.WIRELESS -> R.string.source_wireless
    PowerSource.DOCK -> R.string.source_dock
    PowerSource.NONE -> R.string.source_none
}

@Preview(name = "Ukraine")
@Composable
private fun MeterScreenUkrainePreview() = MeterScreenPreview(FlagTheme.UKRAINE)

@Preview(name = "France")
@Composable
private fun MeterScreenFrancePreview() = MeterScreenPreview(FlagTheme.FRANCE)

@Preview(name = "United Kingdom")
@Composable
private fun MeterScreenUkPreview() = MeterScreenPreview(FlagTheme.UNITED_KINGDOM)

@Preview(name = "Landscape", widthDp = 915, heightDp = 412)
@Composable
private fun MeterScreenLandscapePreview() = MeterScreenPreview(FlagTheme.UKRAINE)

@Composable
private fun MeterScreenPreview(flag: FlagTheme) {
    StrumTheme(flag) {
        MeterScreen(
            MeterUiState(
                latest = BatteryReading(
                    levelPercent = 63f,
                    currentMa = 3150,
                    voltageMv = 4210,
                    temperatureC = 33.4f,
                    status = ChargeStatus.CHARGING,
                    source = PowerSource.AC,
                    timestampMs = 0,
                ),
                powerHistory = List(40) { 10f + (it % 7) },
                chargeTimes = ChargeTimes(toEightyPercent = 12.minutes, toFull = 47.minutes),
            ),
            onLanguageClick = {},
        )
    }
}
