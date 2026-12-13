package com.vloik.strummeter.ui.alerts

import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.vloik.strummeter.R
import com.vloik.strummeter.data.AlertSettings
import com.vloik.strummeter.ui.theme.FlagTheme
import com.vloik.strummeter.ui.theme.StrumTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class AlertsScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    private val changes = mutableListOf<AlertSettings>()

    private fun showScreen(
        settings: AlertSettings?,
        showNotificationsOff: Boolean = false,
        onOpenNotificationSettings: () -> Unit = {},
    ) {
        composeRule.setContent {
            StrumTheme(FlagTheme.UKRAINE) {
                AlertsScreen(
                    settings = settings,
                    showNotificationsOff = showNotificationsOff,
                    onSettingsChange = { changes += it },
                    onOpenNotificationSettings = onOpenNotificationSettings,
                    onBack = {},
                )
            }
        }
    }

    private val switch get() = composeRule.onNode(isToggleable())
    private val sliders get() = composeRule.onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsActions.SetProgress))

    @Test
    fun showsTheSavedLimits() {
        showScreen(AlertSettings(enabled = true, levelPercent = 85, temperatureC = 42))

        composeRule.onNodeWithText(context.getString(R.string.alert_level_setting, 85)).assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.alert_temperature_setting, 42)).assertIsDisplayed()
    }

    @Test
    fun switchTurnsOnTheAlerts() {
        showScreen(AlertSettings(enabled = false))

        switch.assertIsOff().performClick()

        assertEquals(listOf(AlertSettings(enabled = true)), changes)
    }

    @Test
    fun tapOnTheTextAlsoTurnsOnTheAlerts() {
        showScreen(AlertSettings(enabled = false))

        composeRule.onNodeWithText(context.getString(R.string.alerts_enable)).performClick()

        assertEquals(listOf(AlertSettings(enabled = true)), changes)
    }

    @Test
    fun slidersWorkOnlyWhenTheAlertsAreOn() {
        showScreen(AlertSettings(enabled = false))

        sliders[0].assertIsNotEnabled()
        sliders[1].assertIsNotEnabled()
    }

    @Test
    fun levelSliderSavesTheNewLevel() {
        showScreen(AlertSettings(enabled = true))

        sliders[0].assertIsEnabled().performSemanticsAction(SemanticsActions.SetProgress) { it(90f) }

        assertEquals(listOf(AlertSettings(enabled = true, levelPercent = 90)), changes)
    }

    @Test
    fun temperatureSliderSavesTheNewLimit() {
        showScreen(AlertSettings(enabled = true))

        sliders[1].performSemanticsAction(SemanticsActions.SetProgress) { it(45f) }

        assertEquals(listOf(AlertSettings(enabled = true, temperatureC = 45)), changes)
    }

    @Test
    fun messageAndButtonWhenNotificationsAreOff() {
        var opened = false
        showScreen(AlertSettings(), showNotificationsOff = true, onOpenNotificationSettings = { opened = true })

        composeRule.onNodeWithText(context.getString(R.string.notifications_off)).assertIsDisplayed()
        composeRule.onNodeWithText(context.getString(R.string.open_settings)).performClick()

        assertTrue(opened)
    }

    @Test
    fun noMessageWhenNotificationsAreOn() {
        showScreen(AlertSettings(), showNotificationsOff = false)

        composeRule.onAllNodesWithText(context.getString(R.string.notifications_off)).assertCountEquals(0)
    }

    @Test
    fun onlyTheHeaderBeforeTheSettingsAreLoaded() {
        showScreen(settings = null)

        composeRule.onNodeWithText(context.getString(R.string.alerts)).assertIsDisplayed()
        composeRule.onAllNodes(isToggleable()).assertCountEquals(0)
    }
}
