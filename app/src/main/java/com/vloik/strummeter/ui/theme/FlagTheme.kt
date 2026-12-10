package com.vloik.strummeter.ui.theme

import androidx.compose.ui.graphics.Color
import com.vloik.strummeter.language.AppLanguage

private val UkraineBlue = Color(0xFF2E8BFF)
private val UkraineYellow = Color(0xFFFFE03D)
private val FranceBlue = Color(0xFF4D6BFF)
private val FranceRed = Color(0xFFFF3B4E)
private val UkRed = Color(0xFFFF2D55)
private val UkBlue = Color(0xFF3D7BFF)
private val NeonWhite = Color(0xFFF2F6FF)

/**
 * Neon colors of a flag.
 * [primary] is for frames, icons and units. [accent] is for the main values.
 * [gradient] is for the gauge, the graph and the title, in the order of the flag.
 */
enum class FlagTheme(val primary: Color, val accent: Color, val gradient: List<Color>) {
    UKRAINE(primary = UkraineBlue, accent = UkraineYellow, gradient = listOf(UkraineBlue, UkraineYellow)),
    FRANCE(primary = FranceBlue, accent = FranceRed, gradient = listOf(FranceBlue, NeonWhite, FranceRed)),
    UNITED_KINGDOM(primary = UkRed, accent = NeonWhite, gradient = listOf(UkRed, NeonWhite, UkBlue)),
}

/**
 * The flag for the language that the app shows.
 * An unknown language gives the British flag, because the app then shows English texts.
 */
fun flagThemeFor(languageTag: String): FlagTheme = when (AppLanguage.fromTag(languageTag)) {
    AppLanguage.UKRAINIAN -> FlagTheme.UKRAINE
    AppLanguage.FRENCH -> FlagTheme.FRANCE
    AppLanguage.ENGLISH, AppLanguage.SYSTEM -> FlagTheme.UNITED_KINGDOM
}
