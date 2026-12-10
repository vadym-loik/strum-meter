package com.vloik.strummeter.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration

// Colors that are the same in all flag themes: a night-sky background.
val NightBackground = Color(0xFF060912)
val NightSurface = Color(0xFF0D1424)
val TextPrimary = Color(0xFFE8F0FF)
val TextMuted = Color(0xFF7D8BA8)

private val LocalFlagTheme = staticCompositionLocalOf { FlagTheme.UKRAINE }

/** Gives the flag colors of the current theme. */
object StrumTheme {
    val flag: FlagTheme
        @Composable @ReadOnlyComposable get() = LocalFlagTheme.current
}

/** Selects the flag theme from the language of the activity, then applies it. */
@Composable
fun StrumTheme(content: @Composable () -> Unit) {
    val languageTag = LocalConfiguration.current.locales[0].toLanguageTag()
    StrumTheme(flagThemeFor(languageTag), content)
}

@Composable
fun StrumTheme(flag: FlagTheme, content: @Composable () -> Unit) {
    val colorScheme = darkColorScheme(
        primary = flag.primary,
        secondary = flag.accent,
        background = NightBackground,
        surface = NightSurface,
        onPrimary = NightBackground,
        onSecondary = NightBackground,
        onBackground = TextPrimary,
        onSurface = TextPrimary,
        onSurfaceVariant = TextMuted,
    )
    CompositionLocalProvider(LocalFlagTheme provides flag) {
        MaterialTheme(colorScheme = colorScheme, content = content)
    }
}
