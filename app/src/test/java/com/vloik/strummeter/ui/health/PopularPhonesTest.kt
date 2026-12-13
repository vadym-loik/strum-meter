package com.vloik.strummeter.ui.health

import com.vloik.strummeter.data.DESIGN_CAPACITY_RANGE_MAH
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class PopularPhonesTest {

    @Test
    fun `the list has five phones`() {
        assertEquals(5, POPULAR_PHONES.size)
    }

    @Test
    fun `each capacity is a valid design capacity`() {
        POPULAR_PHONES.forEach { assertTrue(it.name, it.typicalMah in DESIGN_CAPACITY_RANGE_MAH) }
    }

    @Test
    fun `each phone is in the list one time`() {
        assertEquals(POPULAR_PHONES.size, POPULAR_PHONES.map { it.name }.toSet().size)
    }
}
