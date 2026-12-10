package com.vloik.strummeter.language

import org.junit.Assert.assertEquals
import org.junit.Test

class AppLanguageTest {

    @Test
    fun knownTagGivesItsLanguage() {
        assertEquals(AppLanguage.UKRAINIAN, AppLanguage.fromTag("uk"))
    }

    @Test
    fun regionalTagGivesTheBaseLanguage() {
        assertEquals(AppLanguage.FRENCH, AppLanguage.fromTag("fr-CA"))
    }

    @Test
    fun noTagGivesSystem() {
        assertEquals(AppLanguage.SYSTEM, AppLanguage.fromTag(null))
    }

    @Test
    fun unknownTagGivesSystem() {
        assertEquals(AppLanguage.SYSTEM, AppLanguage.fromTag("de"))
    }
}
