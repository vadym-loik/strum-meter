package com.vloik.strummeter.ui.health

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.vloik.strummeter.R
import com.vloik.strummeter.data.BatteryHealth
import com.vloik.strummeter.data.DESIGN_CAPACITY_RANGE_MAH
import com.vloik.strummeter.data.HealthStatus
import com.vloik.strummeter.ui.components.NO_VALUE
import com.vloik.strummeter.ui.theme.FlagTheme
import com.vloik.strummeter.ui.theme.StrumTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class HealthScreenTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    private val health = BatteryHealth(
        status = HealthStatus.GOOD,
        technology = "Li-ion",
        cycleCount = 312,
        estimatedCapacityMah = 4620,
    )

    /** Every call of onSaveDesignCapacity. A list, because null is a valid value. */
    private val savedValues = mutableListOf<Int?>()

    private fun showScreen(state: HealthUiState) {
        composeRule.setContent {
            StrumTheme(FlagTheme.UKRAINE) {
                HealthScreen(state, onSaveDesignCapacity = { savedValues += it })
            }
        }
    }

    private fun openDialogAndSave(text: String) {
        composeRule.onNodeWithText(context.getString(R.string.edit)).performScrollTo().performClick()
        composeRule.onNode(hasSetTextAction()).performTextReplacement(text)
        composeRule.onNodeWithText(context.getString(R.string.save)).performClick()
    }

    @Test
    fun waitingTextShowsBeforeTheFirstReading() {
        showScreen(HealthUiState())

        composeRule.onNodeWithText(context.getString(R.string.waiting_for_data)).assertIsDisplayed()
    }

    @Test
    fun showsTheHealthValues() {
        showScreen(HealthUiState(health = health, designCapacityMah = 5000))

        listOf("92 %", "4620 mAh", "5000 mAh", context.getString(R.string.health_good), "312", "Li-ion")
            .forEach { composeRule.onNodeWithText(it).performScrollTo().assertIsDisplayed() }
    }

    @Test
    fun withoutDesignCapacityTheHealthCardAsksForIt() {
        showScreen(HealthUiState(health = health, designCapacityMah = null))

        composeRule.onNodeWithText(context.getString(R.string.enter_design_capacity)).performClick()

        // The tap opens the dialog with the input field.
        composeRule.onNode(hasSetTextAction()).assertIsDisplayed()
    }

    @Test
    fun withDesignCapacityButNoEstimateTheHealthCardShowsADash() {
        showScreen(HealthUiState(health = health.copy(estimatedCapacityMah = null), designCapacityMah = 5000))

        composeRule.onAllNodesWithText(context.getString(R.string.enter_design_capacity)).assertCountEquals(0)
        // One dash for the health, one for the estimated capacity.
        composeRule.onAllNodesWithText(NO_VALUE).assertCountEquals(2)
    }

    @Test
    fun validDesignCapacityIsSaved() {
        showScreen(HealthUiState(health = health))

        openDialogAndSave("5000")

        assertEquals(listOf<Int?>(5000), savedValues)
    }

    @Test
    fun fieldAcceptsDigitsOnly() {
        showScreen(HealthUiState(health = health))

        openDialogAndSave("4-5.0,0")

        assertEquals(listOf<Int?>(4500), savedValues)
    }

    @Test
    fun tapOnAPopularPhoneUsesItsCapacity() {
        showScreen(HealthUiState(health = health))
        val pixel = POPULAR_PHONES.single { it.name.contains("Pixel") }

        composeRule.onNodeWithText(context.getString(R.string.edit)).performScrollTo().performClick()
        composeRule.onNodeWithText(context.getString(R.string.design_capacity_instruction)).assertIsDisplayed()
        composeRule.onNodeWithText(pixel.name).performScrollTo().performClick()
        composeRule.onNodeWithText(context.getString(R.string.save)).performClick()

        assertEquals(listOf<Int?>(pixel.typicalMah), savedValues)
    }

    @Test
    fun emptyFieldRemovesTheDesignCapacity() {
        showScreen(HealthUiState(health = health, designCapacityMah = 5000))

        openDialogAndSave("")

        assertEquals(listOf<Int?>(null), savedValues)
    }

    @Test
    fun invalidDesignCapacityShowsAnErrorAndIsNotSaved() {
        showScreen(HealthUiState(health = health))

        openDialogAndSave("99")

        val error = context.getString(
            R.string.design_capacity_error,
            DESIGN_CAPACITY_RANGE_MAH.first,
            DESIGN_CAPACITY_RANGE_MAH.last,
        )
        composeRule.onNodeWithText(error).assertIsDisplayed()
        assertTrue(savedValues.isEmpty())
    }
}
