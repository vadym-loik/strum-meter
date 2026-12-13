package com.vloik.strummeter.ui.meter

import org.junit.Assert.assertEquals
import org.junit.Test

class CurrentFormatTest {

    @Test
    fun `charging current has no sign`() {
        assertEquals("900 mA", formatCurrentMa(900))
    }

    @Test
    fun `discharging current has a minus sign`() {
        assertEquals("\u2212900 mA", formatCurrentMa(-900))
    }

    @Test
    fun `zero current has no sign`() {
        assertEquals("0 mA", formatCurrentMa(0))
    }
}
