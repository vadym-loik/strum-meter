package com.vloik.strummeter

import android.content.pm.ActivityInfo
import android.content.res.Configuration
import androidx.annotation.StringRes
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.vloik.strummeter.language.AppLanguage
import com.vloik.strummeter.language.applyAppLanguage
import com.vloik.strummeter.ui.AppPage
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

    private fun text(@StringRes id: Int) = context.getString(id)

    private fun waitForText(text: String) = composeRule.waitUntilAtLeastOneExists(hasText(text), TIMEOUT_MS)

    private fun dot(page: AppPage) = composeRule.onNodeWithContentDescription(text(page.title))

    private fun swipeToNextPage() = composeRule.onRoot().performTouchInput { swipeLeft() }

    private fun swipeToPreviousPage() = composeRule.onRoot().performTouchInput { swipeRight() }

    /** The system Back button. */
    private fun pressBack() {
        composeRule.activityRule.scenario.onActivity { it.onBackPressedDispatcher.onBackPressed() }
    }

    @Test
    fun appStartsOnTheChargingPage() {
        waitForText(text(R.string.current))

        dot(AppPage.METER).assertIsSelected()
        AppPage.entries.drop(1).forEach { dot(it).assertIsNotSelected() }
    }

    @Test
    fun swipeLeftOpensTheNextPagesAndSwipeRightGoesBack() {
        waitForText(text(R.string.current))

        swipeToNextPage()
        waitForText(text(R.string.record_history))
        swipeToNextPage()
        waitForText(text(R.string.design_capacity))
        swipeToNextPage()
        waitForText(text(R.string.alerts_enable))
        dot(AppPage.SETTINGS).assertIsSelected()

        swipeToPreviousPage()
        waitForText(text(R.string.design_capacity))
        dot(AppPage.HEALTH).assertIsSelected()
    }

    @Test
    fun tapOnADotOpensItsPage() {
        dot(AppPage.HEALTH).performClick()

        waitForText(text(R.string.design_capacity))
        dot(AppPage.HEALTH).assertIsSelected()
    }

    @Test
    fun backOnAnotherPageGoesToTheFirstPage() {
        dot(AppPage.SETTINGS).performClick()
        waitForText(text(R.string.alerts_enable))

        pressBack()

        waitForText(text(R.string.current))
        dot(AppPage.METER).assertIsSelected()
    }

    @Test
    fun selectingALanguageChangesTheTextsAndStaysOnTheSettingsPage() {
        dot(AppPage.SETTINGS).performClick()
        composeRule.onNodeWithText(AppLanguage.UKRAINIAN.nativeName!!).performScrollTo().performClick()

        // Android recreates the activity in the new language. The pager keeps the settings page.
        waitForText(stringIn("uk", R.string.settings))
        composeRule.onNodeWithText(stringIn("uk", R.string.alerts_enable)).assertIsDisplayed()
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
