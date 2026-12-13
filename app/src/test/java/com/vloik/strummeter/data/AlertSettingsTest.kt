package com.vloik.strummeter.data

import org.junit.Assert.assertThrows
import org.junit.Test

class AlertSettingsTest {

    @Test
    fun `the limits of the ranges are valid`() {
        AlertSettings(levelPercent = 50, temperatureC = 35)
        AlertSettings(levelPercent = 100, temperatureC = 50)
    }

    @Test
    fun `values out of the ranges are rejected`() {
        assertThrows(IllegalArgumentException::class.java) { AlertSettings(levelPercent = 49) }
        assertThrows(IllegalArgumentException::class.java) { AlertSettings(levelPercent = 101) }
        assertThrows(IllegalArgumentException::class.java) { AlertSettings(temperatureC = 34) }
        assertThrows(IllegalArgumentException::class.java) { AlertSettings(temperatureC = 51) }
    }
}
