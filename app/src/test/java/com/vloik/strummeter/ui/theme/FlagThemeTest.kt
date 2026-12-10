package com.vloik.strummeter.ui.theme

import org.junit.Assert.assertEquals
import org.junit.Test

class FlagThemeTest {

    @Test
    fun ukrainianGivesUkraineFlag() {
        assertEquals(FlagTheme.UKRAINE, flagThemeFor("uk-UA"))
    }

    @Test
    fun frenchGivesFranceFlag() {
        assertEquals(FlagTheme.FRANCE, flagThemeFor("fr-FR"))
    }

    @Test
    fun englishGivesUkFlag() {
        assertEquals(FlagTheme.UNITED_KINGDOM, flagThemeFor("en-US"))
    }

    @Test
    fun unsupportedLanguageGivesUkFlagLikeTheEnglishTexts() {
        assertEquals(FlagTheme.UNITED_KINGDOM, flagThemeFor("de-DE"))
    }
}
