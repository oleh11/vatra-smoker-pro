package com.oleh11.vatrasmoker.service

import com.oleh11.vatrasmoker.data.model.ConnectionState
import com.oleh11.vatrasmoker.data.model.SmokerPowerMode
import com.oleh11.vatrasmoker.data.model.SmokerState
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class TargetReachedTrackerTest {
    private val linked = ConnectionState.SimulatorActive()
    private val tracker = TargetReachedTracker()

    private fun at(current: Int, set: Int = 225, mode: SmokerPowerMode = SmokerPowerMode.RUNNING) =
        SmokerState(powerMode = mode, currentChamberTempF = current, targetChamberTempF = set)

    @Test
    fun `alerts once when heating up to the set temperature`() {
        assertFalse(tracker.update(linked, at(100)))
        assertFalse(tracker.update(linked, at(224)))
        assertTrue(tracker.update(linked, at(226)))
        assertFalse(tracker.update(linked, at(210)))
        assertFalse(tracker.update(linked, at(225)))
    }

    @Test
    fun `a new setting alerts again, also when cooling down to it`() {
        tracker.update(linked, at(100))
        tracker.update(linked, at(225))
        assertFalse(tracker.update(linked, at(225, set = 180)))
        assertTrue(tracker.update(linked, at(180, set = 180)))
    }

    @Test
    fun `stays quiet when already at temperature or the grill is off`() {
        assertFalse(tracker.update(linked, at(223)))
        assertFalse(tracker.update(linked, at(225)))
        assertFalse(tracker.update(linked, at(100, mode = SmokerPowerMode.OFF)))
        assertFalse(tracker.update(linked, at(225, mode = SmokerPowerMode.OFF)))
    }

    @Test
    fun `a reconnect keeps waiting, a disconnect starts over`() {
        tracker.update(linked, at(100))
        assertFalse(tracker.update(ConnectionState.Connecting("Grill", "00"), at(230)))
        assertTrue(tracker.update(linked, at(230)))
        tracker.update(ConnectionState.Disconnected, at(230))
        assertFalse(tracker.update(linked, at(100)))
        assertTrue(tracker.update(linked, at(225)))
    }
}
