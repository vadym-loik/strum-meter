package com.vloik.strummeter.ui.components

import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vloik.strummeter.ui.theme.FlagTheme
import com.vloik.strummeter.ui.theme.StrumTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PageIndicatorTest {

    @get:Rule
    val composeRule = createComposeRule()

    private val titles = listOf("One", "Two", "Three", "Four")
    private val clicked = mutableListOf<Int>()

    private fun showIndicator(currentPage: Int) {
        composeRule.setContent {
            StrumTheme(FlagTheme.UKRAINE) {
                PageIndicator(titles, currentPage, onPageClick = { clicked += it })
            }
        }
    }

    @Test
    fun onlyTheDotOfTheCurrentPageIsSelected() {
        showIndicator(currentPage = 2)

        titles.forEachIndexed { index, title ->
            val dot = composeRule.onNodeWithContentDescription(title)
            if (index == 2) dot.assertIsSelected() else dot.assertIsNotSelected()
        }
    }

    @Test
    fun tapOnADotGivesItsPage() {
        showIndicator(currentPage = 0)

        composeRule.onNodeWithContentDescription("Four").performClick()
        composeRule.onNodeWithContentDescription("Two").performClick()

        assertEquals(listOf(3, 1), clicked)
    }
}
