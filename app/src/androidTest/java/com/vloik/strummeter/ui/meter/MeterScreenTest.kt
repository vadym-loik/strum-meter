package com.vloik.strummeter.ui.meter

import androidx.annotation.StringRes
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.vloik.strummeter.R
import com.vloik.strummeter.data.BatteryReading
import com.vloik.strummeter.data.ChargeStatus
import com.vloik.strummeter.data.ChargeTimes
import com.vloik.strummeter.data.PowerSource
import com.vloik.strummeter.ui.components.NO_VALUE
import com.vloik.strummeter.ui.theme.FlagTheme
import com.vloik.strummeter.ui.theme.StrumTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import kotlin.time.Duration.Companion.minutes

/** Tests the meter screen with fixed data, so the results do not depend on the phone battery. */
@RunWith(AndroidJUnit4::class)
class MeterScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    private fun string(@StringRes id: Int) = context.getString(id)

    private fun reading(
        currentMa: Int = 3150,
        status: ChargeStatus = ChargeStatus.CHARGING,
        source: PowerSource = PowerSource.AC,
    ) = BatteryReading(
        levelPercent = 63f,
        currentMa = currentMa,
        voltageMv = 4210,
        temperatureC = 33.4f,
        status = status,
        source = source,
        timestampMs = 0,
    )

    private fun showScreen(state: MeterUiState, onMenuItemClick: (MeterMenuItem) -> Unit = {}) {
        composeRule.setContent {
            StrumTheme(FlagTheme.UKRAINE) {
                MeterScreen(state, onMenuItemClick)
            }
        }
    }

    @Test
    fun waitingTextShowsBeforeTheFirstReading() {
        showScreen(MeterUiState())

        composeRule.onNodeWithText(string(R.string.waiting_for_data)).assertIsDisplayed()
    }

    @Test
    fun showsTheBatteryValues() {
        showScreen(MeterUiState(latest = reading(), powerHistory = listOf(10f, 12f)))

        // The app formats the numbers in the phone language, for example "4.21" or "4,21".
        listOf("3150 mA", "%.2f V".format(4.21f), "%.1f °C".format(33.4f), "63 %")
            .forEach { composeRule.onNodeWithText(it).performScrollTo().assertIsDisplayed() }
    }

    @Test
    fun showsTheChargeTimes() {
        showScreen(
            MeterUiState(
                latest = reading(),
                chargeTimes = ChargeTimes(toEightyPercent = 25.minutes, toFull = 70.minutes),
            ),
        )

        composeRule.onNodeWithText(context.getString(R.string.time_to_level, 80)).performScrollTo().assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.duration_minutes, 25L)).assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.time_to_level, 100)).assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.duration_hours_minutes, 1L, 10L)).assertIsDisplayed()
    }

    @Test
    fun chargeTimesShowADashWithoutAnEstimate() {
        showScreen(MeterUiState(latest = reading(), chargeTimes = ChargeTimes.NONE))

        composeRule.onAllNodesWithText(NO_VALUE).assertCountEquals(2)
    }

    @Test
    fun statusChipShowsTheStatusAndTheSource() {
        showScreen(MeterUiState(latest = reading()))

        val expected = "${string(R.string.status_charging)} · ${string(R.string.source_ac)}".uppercase()
        composeRule.onNodeWithText(expected).assertIsDisplayed()
    }

    @Test
    fun dischargingCurrentHasAMinusSign() {
        showScreen(
            MeterUiState(
                latest = reading(currentMa = -900, status = ChargeStatus.DISCHARGING, source = PowerSource.NONE),
            ),
        )

        composeRule.onNodeWithText("\u2212900 mA").assertIsDisplayed()
        composeRule.onNodeWithText(string(R.string.status_discharging).uppercase()).assertIsDisplayed()
    }

    @Test
    fun eachMenuItemCallsTheCallback() {
        val clicked = mutableListOf<MeterMenuItem>()
        showScreen(MeterUiState(latest = reading()), onMenuItemClick = { clicked += it })

        MeterMenuItem.entries.forEach { item ->
            composeRule.onNodeWithContentDescription(string(R.string.more_options)).performClick()
            composeRule.onNodeWithText(string(item.label)).performClick()
        }

        assertEquals(MeterMenuItem.entries, clicked)
    }
}
