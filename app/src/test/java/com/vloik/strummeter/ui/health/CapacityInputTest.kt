package com.vloik.strummeter.ui.health

import org.junit.Assert.assertEquals
import org.junit.Test

class CapacityInputTest {

    @Test
    fun `empty text removes the value`() {
        assertEquals(CapacityInput.Empty, parseCapacityInput(""))
        assertEquals(CapacityInput.Empty, parseCapacityInput("   "))
    }

    @Test
    fun `a number in the range is valid`() {
        assertEquals(CapacityInput.Valid(5000), parseCapacityInput("5000"))
        assertEquals(CapacityInput.Valid(5000), parseCapacityInput(" 5000 "))
    }

    @Test
    fun `the limits of the range are valid`() {
        assertEquals(CapacityInput.Valid(500), parseCapacityInput("500"))
        assertEquals(CapacityInput.Valid(30_000), parseCapacityInput("30000"))
    }

    @Test
    fun `a number out of the range is invalid`() {
        assertEquals(CapacityInput.Invalid, parseCapacityInput("499"))
        assertEquals(CapacityInput.Invalid, parseCapacityInput("30001"))
        assertEquals(CapacityInput.Invalid, parseCapacityInput("-5000"))
    }

    @Test
    fun `text that is not a whole number is invalid`() {
        assertEquals(CapacityInput.Invalid, parseCapacityInput("abc"))
        assertEquals(CapacityInput.Invalid, parseCapacityInput("5000.5"))
        assertEquals(CapacityInput.Invalid, parseCapacityInput("5 000"))
    }
}
