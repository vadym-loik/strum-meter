package com.vloik.strummeter.ui.history

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToNode
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.hasScrollAction
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.vloik.strummeter.R
import com.vloik.strummeter.data.history.SessionSummary
import com.vloik.strummeter.ui.theme.FlagTheme
import com.vloik.strummeter.ui.theme.StrumTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HistoryScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    private val hour = 3_600_000L
    private val sessions = listOf(
        SessionSummary(2, 1_800_000_000_000, 1_800_000_000_000 + hour, 23f, 80f, 2150, 18.4f, 36.1f),
        SessionSummary(1, 1_799_900_000_000, 1_799_900_000_000 + hour, 41f, 100f, null, 7.5f, 31.0f),
    )

    private val clickedSessions = mutableListOf<Long>()
    private val enabledChanges = mutableListOf<Boolean>()
    private var deleted = false

    private fun showScreen(state: HistoryUiState) {
        composeRule.setContent {
            StrumTheme(FlagTheme.UKRAINE) {
                HistoryScreen(
                    state = state,
                    onSessionClick = { clickedSessions += it },
                    onEnabledChange = { enabledChanges += it },
                    onDeleteAll = { deleted = true },
                    onBack = {},
                )
            }
        }
    }

    private fun scrollTo(text: String) {
        composeRule.onNode(hasScrollAction()).performScrollToNode(hasText(text))
    }

    @Test
    fun emptyHistoryShowsAMessageAndNoDeleteButton() {
        showScreen(HistoryUiState(sessions = emptyList()))

        composeRule.onNodeWithText(context.getString(R.string.no_sessions)).assertIsDisplayed()
        composeRule.onAllNodesWithText(context.getString(R.string.delete_history)).assertCountEquals(0)
    }

    @Test
    fun showsOneRowForEachSession() {
        showScreen(HistoryUiState(sessions = sessions))

        composeRule.onNodeWithText("23 % → 80 %", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("41 % → 100 %", substring = true).assertIsDisplayed()
        composeRule.onNodeWithText("+2150 mAh", substring = true).assertIsDisplayed()
    }

    @Test
    fun tapOnARowOpensTheSession() {
        showScreen(HistoryUiState(sessions = sessions))

        composeRule.onNodeWithText("41 % → 100 %", substring = true).performClick()

        assertEquals(listOf(1L), clickedSessions)
    }

    @Test
    fun switchTurnsOffTheHistory() {
        showScreen(HistoryUiState(sessions = sessions, enabled = true))

        composeRule.onNode(isToggleable()).assertIsOn().performClick()

        assertEquals(listOf(false), enabledChanges)
    }

    @Test
    fun deleteNeedsAConfirmation() {
        showScreen(HistoryUiState(sessions = sessions))
        val deleteHistory = context.getString(R.string.delete_history)

        scrollTo(deleteHistory)
        composeRule.onNodeWithText(deleteHistory).performClick()
        assertFalse(deleted)

        composeRule.onNodeWithText(context.getString(R.string.delete)).performClick()
        assertTrue(deleted)
    }

    @Test
    fun cancelKeepsTheHistory() {
        showScreen(HistoryUiState(sessions = sessions))
        val deleteHistory = context.getString(R.string.delete_history)

        scrollTo(deleteHistory)
        composeRule.onNodeWithText(deleteHistory).performClick()
        composeRule.onNodeWithText(context.getString(R.string.cancel)).performClick()

        assertFalse(deleted)
        composeRule.onAllNodesWithText(context.getString(R.string.delete_history_question)).assertCountEquals(0)
    }
}
