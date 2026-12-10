package com.vloik.strummeter.language

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat

/**
 * The languages that the user can select in the app.
 * [tag] is the BCP 47 language tag. SYSTEM has no tag: the app follows the phone.
 * [nativeName] is the name in the language itself, so every user can find their language.
 */
enum class AppLanguage(val tag: String?, val nativeName: String?) {
    SYSTEM(null, null),
    ENGLISH("en", "English"),
    UKRAINIAN("uk", "Українська"),
    FRENCH("fr", "Français");

    companion object {
        /** Finds the language for a tag such as "fr" or "fr-CA". Unknown or empty tags give SYSTEM. */
        fun fromTag(tag: String?): AppLanguage {
            val language = tag?.substringBefore('-')
            return entries.firstOrNull { it.tag != null && it.tag == language } ?: SYSTEM
        }
    }
}

/** The language that the user selected in the app, or SYSTEM. */
fun currentAppLanguage(): AppLanguage =
    AppLanguage.fromTag(AppCompatDelegate.getApplicationLocales()[0]?.toLanguageTag())

/** Applies the language to the whole app and saves it. Android recreates the open activities. */
fun applyAppLanguage(language: AppLanguage) {
    val locales = language.tag
        ?.let { LocaleListCompat.forLanguageTags(it) }
        ?: LocaleListCompat.getEmptyLocaleList()
    AppCompatDelegate.setApplicationLocales(locales)
}
