package com.oleh11.vatrasmoker.service

import com.oleh11.vatrasmoker.data.model.ConnectionState
import com.oleh11.vatrasmoker.data.model.SmokerPowerMode
import com.oleh11.vatrasmoker.data.model.SmokerState
import kotlin.math.abs

/** Spots the moment the grill temperature gets to the set temperature, once for each setting. */
class TargetReachedTracker {

    private var target: Int? = null
    private var heating = true
    private var done = false

    /** Returns true only on the update where the grill reaches the set temperature. */
    fun update(connection: ConnectionState, state: SmokerState): Boolean {
        when (connection) {
            is ConnectionState.Connected, is ConnectionState.SimulatorActive -> Unit
            // A dropped link that is being retried: remember where we were
            is ConnectionState.Connecting, is ConnectionState.Authenticating -> return false
            else -> {
                target = null
                return false
            }
        }
        if (state.powerMode != SmokerPowerMode.RUNNING && state.powerMode != SmokerPowerMode.STARTUP) {
            target = null
            return false
        }

        val set = state.targetChamberTempF
        val current = state.currentChamberTempF
        if (set != target) {
            target = set
            heating = current < set
            // Already about there, so there is nothing to wait for
            done = abs(set - current) <= ALREADY_THERE_F
            return false
        }
        if (done) return false
        done = if (heating) current >= set else current <= set
        return done
    }

    private companion object {
        const val ALREADY_THERE_F = 5
    }
}
