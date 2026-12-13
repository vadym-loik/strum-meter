package com.vloik.strummeter.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class BatteryHealthTest {

    @Test
    fun `full capacity is the charge divided by the level`() {
        // 2 310 000 µAh at 50 % gives 4 620 000 µAh at 100 %.
        assertEquals(4620, estimateFullCapacityMah(2_310_000, 50f))
    }

    @Test
    fun `full capacity needs a level of 20 percent or more`() {
        assertEquals(4620, estimateFullCapacityMah(924_000, 20f))
        assertNull(estimateFullCapacityMah(877_800, 19f))
    }

    @Test
    fun `full capacity needs a charge counter`() {
        assertNull(estimateFullCapacityMah(null, 50f))
    }

    @Test
    fun `health is the estimated capacity as a percent of the design capacity`() {
        assertEquals(92, healthPercent(4620, 5000))
    }

    @Test
    fun `a new battery can give more than 100 percent`() {
        assertEquals(102, healthPercent(5100, 5000))
    }

    @Test
    fun `health needs both capacities`() {
        assertNull(healthPercent(null, 5000))
        assertNull(healthPercent(4620, null))
    }
}
