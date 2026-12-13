package com.vloik.strummeter

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.vloik.strummeter.language.AppLanguage
import com.vloik.strummeter.language.applyAppLanguage
import com.vloik.strummeter.ui.meter.MeterMenuItem
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.util.Locale

private const val TIMEOUT_MS = 5_000L

/** End-to-end tests: the real activity with the real battery of the device. */
@OptIn(ExperimentalTestApi::class)
@RunWith(AndroidJUnit4::class)
class MainActivityTest {

    @get:Rule
    val composeRule = createAndroidComposeRule<MainActivity>()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    /** Gives a string in the language of [languageTag], not in the current language. */
    private fun stringIn(languageTag: String, @StringRes id: Int): String {
        val configuration = Configuration(context.resources.configuration).apply {
            setLocale(Locale.forLanguageTag(languageTag))
        }
        return context.createConfigurationContext(configuration).getString(id)
    }

    @After
    fun resetLanguage() {
        InstrumentationRegistry.getInstrumentation().runOnMainSync { applyAppLanguage(AppLanguage.SYSTEM) }
    }

    @Test
    fun showsLiveBatteryData() {
        composeRule.waitUntilAtLeastOneExists(hasText("mA", substring = true), TIMEOUT_MS)

        composeRule.onNodeWithText(context.getString(R.string.current)).assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.power)).assertIsDisplayed()
    }

    private fun openMenuItem(item: MeterMenuItem) {
        composeRule.onNodeWithContentDescription(context.getString(R.string.more_options)).performClick()
        composeRule.onNodeWithText(context.getString(item.label)).performClick()
    }

    /** The system Back button, not the arrow on the screen. */
    private fun pressBack() {
        composeRule.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
    }

    @Test
    fun healthMenuItemOpensTheHealthScreenAndBackReturns() {
        openMenuItem(MeterMenuItem.HEALTH)
        composeRule.waitUntilAtLeastOneExists(hasText(context.getString(R.string.design_capacity)), TIMEOUT_MS)

        pressBack()

        composeRule.waitUntilAtLeastOneExists(hasText(context.getString(R.string.current)), TIMEOUT_MS)
    }

    @Test
    fun historyMenuItemOpensTheHistoryScreenAndBackReturns() {
        openMenuItem(MeterMenuItem.HISTORY)
        composeRule.waitUntilAtLeastOneExists(hasText(context.getString(R.string.record_history)), TIMEOUT_MS)

        pressBack()

        composeRule.waitUntilAtLeastOneExists(hasText(context.getString(R.string.current)), TIMEOUT_MS)
    }

    @Test
    fun alertsMenuItemOpensTheAlertsScreenAndBackReturns() {
        openMenuItem(MeterMenuItem.ALERTS)
        composeRule.waitUntilAtLeastOneExists(hasText(context.getString(R.string.alerts_enable)), TIMEOUT_MS)

        pressBack()

        composeRule.waitUntilAtLeastOneExists(hasText(context.getString(R.string.current)), TIMEOUT_MS)
    }

    @Test
    fun selectingALanguageChangesTheTexts() {
        openMenuItem(MeterMenuItem.LANGUAGE)
        composeRule.onNodeWithText(AppLanguage.UKRAINIAN.nativeName!!).performClick()

        // Android recreates the activity in the new language.
        composeRule.waitUntilAtLeastOneExists(hasText(stringIn("uk", R.string.current)), TIMEOUT_MS)
        composeRule.onNodeWithText(stringIn("uk", R.string.power)).assertIsDisplayed()
    }

    @Test
    fun landscapeShowsEverythingWithoutScrolling() {
        composeRule.activityRule.scenario.onActivity {
            it.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
        }

        composeRule.waitUntilAtLeastOneExists(hasText(context.getString(R.string.power_last_minute)), TIMEOUT_MS)
        val labels = listOf(R.string.power, R.string.current, R.string.voltage, R.string.temperature, R.string.level, R.string.power_last_minute)
            .map { context.getString(it) } +
            listOf(context.getString(R.string.time_to_level, 80), context.getString(R.string.time_to_full))
        labels.forEach { composeRule.onNodeWithText(it).assertIsDisplayed() }
    }
}
