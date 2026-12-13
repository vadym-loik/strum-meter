package com.vloik.strummeter.ui.history

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.vloik.strummeter.R
import com.vloik.strummeter.data.history.HistorySample
import com.vloik.strummeter.data.history.SessionDetail
import com.vloik.strummeter.data.history.summarize
import com.vloik.strummeter.ui.theme.FlagTheme
import com.vloik.strummeter.ui.theme.StrumTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SessionScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    private fun showScreen(detail: SessionDetail?) {
        composeRule.setContent {
            StrumTheme(FlagTheme.UKRAINE) {
                SessionScreen(detail, onBack = {})
            }
        }
    }

    @Test
    fun showsTheSummaryOfTheSession() {
        val start = 1_800_000_000_000L
        val samples = listOf(
            HistorySample(start, 23f, 12f, 31f, 1_050_000),
            HistorySample(start + 1_800_000, 55f, 18.4f, 36.1f, 2_200_000),
            HistorySample(start + 3_600_000, 80f, 6f, 33f, 3_200_000),
        )
        showScreen(SessionDetail(summarize(1, samples)!!, samples))

        // The app formats the numbers in the phone language, for example "18.4" or "18,4".
        listOf(
            formatDateTime(start),
            context.getString(R.string.duration_hours_minutes, 1L, 0L),
            "23 % → 80 %",
            "+2150 mAh",
            formatPower(18.4f),
            formatTemperature(36.1f),
        ).forEach { composeRule.onNodeWithText(it).performScrollTo().assertIsDisplayed() }
    }

    @Test
    fun onlyTheHeaderBeforeTheSessionIsLoaded() {
        showScreen(detail = null)

        composeRule.onNodeWithText(context.getString(R.string.session)).assertIsDisplayed()
    }
}
