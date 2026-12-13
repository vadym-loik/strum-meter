package com.vloik.strummeter.language

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.vloik.strummeter.R
import com.vloik.strummeter.ui.theme.FlagTheme
import com.vloik.strummeter.ui.theme.StrumTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class LanguageDialogTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    private fun AppLanguage.displayName() = nativeName ?: context.getString(R.string.system_default)

    private fun showDialog(
        selected: AppLanguage = AppLanguage.SYSTEM,
        onSelect: (AppLanguage) -> Unit = {},
        onDismiss: () -> Unit = {},
    ) {
        composeRule.setContent {
            StrumTheme(FlagTheme.UKRAINE) {
                LanguageDialog(selected, onSelect, onDismiss)
            }
        }
    }

    @Test
    fun showsAllLanguages() {
        showDialog()

        AppLanguage.entries.forEach { composeRule.onNodeWithText(it.displayName()).assertIsDisplayed() }
    }

    @Test
    fun marksOnlyTheSelectedLanguage() {
        showDialog(selected = AppLanguage.FRENCH)

        AppLanguage.entries.forEach { language ->
            val node = composeRule.onNodeWithText(language.displayName())
            if (language == AppLanguage.FRENCH) node.assertIsSelected() else node.assertIsNotSelected()
        }
    }

    @Test
    fun clickOnALanguageSelectsIt() {
        var selected: AppLanguage? = null
        showDialog(onSelect = { selected = it })

        composeRule.onNodeWithText(AppLanguage.UKRAINIAN.displayName()).performClick()

        assertEquals(AppLanguage.UKRAINIAN, selected)
    }

    @Test
    fun closeButtonDismissesTheDialog() {
        var dismissed = false
        showDialog(onDismiss = { dismissed = true })

        composeRule.onNodeWithText(context.getString(R.string.close)).performClick()

        assertTrue(dismissed)
    }
}
