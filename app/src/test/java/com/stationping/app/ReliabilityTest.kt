package com.stationping.app

import com.stationping.app.journey.*
import org.junit.Assert.*
import org.junit.Test

class ReliabilityTest {
    private val place = Destination("Test", 1.0, 2.0)

    @Test fun first_alarm_wins_and_cancel_prevents_late_backup() {
        val engine = JourneyEngine()
        engine.start(place, 1000.0)
        assertTrue(engine.ring(true).timed)
        assertTrue(engine.accept(Fix(1.0, 2.0, 1f, 1), 1).timed)
        engine.dismiss()
        assertEquals(TripState.COMPLETED, engine.ring(true).state)
        engine.start(place, 1000.0)
        engine.accept(Fix(1.0, 2.0, 1f, 2), 2)
        assertFalse(engine.ring(true).timed)
        engine.cancel()
        assertEquals(TripState.CANCELLED, engine.ring(true).state)
    }

    @Test fun stale_signal_accounts_for_saver_interval() {
        assertEquals(SignalAction.OK, signalAction(120000, 120000))
        assertEquals(SignalAction.WAIT, signalAction(31000, 5000))
        assertEquals(SignalAction.RETRY, signalAction(240000, 120000))
        assertEquals(SignalAction.WARN, signalAction(420000, 120000))
    }

    @Test fun motion_changes_cadence_only_outside_protected_zone() {
        val stationary = Fix(1.0, 2.0, 5f, 100, 0f)
        fun interval(distance: Double, fix: Fix) = updateIntervalMillis(distance, 5000.0, CheckMode.SAVER, fix)
        assertEquals(5000L, interval(15000.0, stationary))
        assertEquals(120000L, interval(30000.0, stationary))
        assertEquals(30000L, interval(30000.0, stationary.copy(speedMps = 40f)))
        assertEquals(30000L, interval(30000.0, stationary.copy(accuracyMeters = 90f)))
    }
}
