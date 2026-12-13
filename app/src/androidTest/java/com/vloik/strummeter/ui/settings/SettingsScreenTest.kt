package com.vloik.strummeter.ui.settings

import androidx.compose.material3.Text
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.vloik.strummeter.R
import com.vloik.strummeter.ui.theme.FlagTheme
import com.vloik.strummeter.ui.theme.StrumTheme
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class SettingsScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun showsTheTitleTheSectionTitlesAndBothSections() {
        composeRule.setContent {
            StrumTheme(FlagTheme.UKRAINE) {
                SettingsScreen(
                    alertsSection = { Text("alerts content") },
                    languageSection = { Text("language content") },
                )
            }
        }

        listOf(
            context.getString(R.string.settings),
            context.getString(R.string.alerts).uppercase(),
            "alerts content",
            context.getString(R.string.language).uppercase(),
            "language content",
        ).forEach { composeRule.onNodeWithText(it).assertIsDisplayed() }
    }
}
