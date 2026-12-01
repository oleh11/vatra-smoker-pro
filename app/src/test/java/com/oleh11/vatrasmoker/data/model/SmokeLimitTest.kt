package com.oleh11.vatrasmoker.data.model

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class SmokeLimitTest {
    @Test
    fun `smoke level is selectable up to 350 and not above`() {
        assertTrue(SmokerState.smokeSelectable(225))
        assertTrue(SmokerState.smokeSelectable(350))
        assertFalse(SmokerState.smokeSelectable(351))
        assertFalse(SmokerState.smokeSelectable(500))
    }
}
