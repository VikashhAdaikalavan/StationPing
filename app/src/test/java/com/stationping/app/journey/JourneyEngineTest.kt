package com.stationping.app.journey

import org.junit.Assert.*
import org.junit.Test

class JourneyEngineTest {
    private val destination = Destination("Test", 0.0, 0.0)
    @Test fun haversine_reference_and_antimeridian() {
        assertEquals(111194.9, distanceMeters(0.0, 0.0, 0.0, 1.0), 1.0)
        assertEquals(222389.8, distanceMeters(0.0, 179.0, 0.0, -179.0), 1.0)
        assertEquals(0.0, distanceMeters(90.0, 0.0, 90.0, 0.0), 0.001)
    }
    @Test fun starts_inside_and_does_not_repeat() {
        val engine = JourneyEngine()
        engine.start(destination, 5000.0)
        assertEquals(TripState.ALARM_TRIGGERED, engine.accept(Fix(0.0, 0.0, 10f, 100), 100).state)
        engine.dismiss()
        assertEquals(TripState.COMPLETED, engine.accept(Fix(0.0, 0.0, 10f, 200), 200).state)
    }
    @Test fun stale_inaccurate_invalid_and_future_fixes_are_rejected() {
        val engine = JourneyEngine()
        engine.start(destination, 5000.0)
        listOf(Fix(0.0, 0.0, 101f, 40000), Fix(0.0, 0.0, 1f, 1),
            Fix(Double.NaN, 0.0, 1f, 40000), Fix(0.0, 0.0, 1f, 50000)).forEach {
            assertEquals(TripState.ACQUIRING_LOCATION, engine.accept(it, 40000).state)
        }
    }
    @Test fun cancellation_wins_over_late_fixes() {
        val engine = JourneyEngine()
        engine.start(destination, 5000.0)
        engine.cancel()
        assertEquals(TripState.CANCELLED, engine.accept(Fix(0.0, 0.0, 10f, 100), 100).state)
    }
    @Test fun signal_loss_recovers_and_old_fix_is_ignored() {
        val engine = JourneyEngine()
        engine.start(destination, 5000.0)
        engine.accept(Fix(1.0, 0.0, 10f, 100), 100)
        engine.unavailable("Signal lost")
        assertEquals(TripState.LOCATION_UNAVAILABLE, engine.accept(Fix(0.0, 0.0, 10f, 90), 100).state)
        assertEquals(TripState.TRACKING, engine.accept(Fix(1.0, 0.0, 10f, 200), 200).state)
        assertEquals(TripState.INTERRUPTED, engine.interrupt("Stopped").state)
    }
    @Test fun exact_boundary_triggers() {
        val longitude = Math.toDegrees(5000.0 / 6_371_000.0)
        val engine = JourneyEngine()
        engine.start(destination, 5000.00001)
        assertEquals(TripState.ALARM_TRIGGERED, engine.accept(Fix(0.0, longitude, 1f, 1), 1).state)
    }
    @Test(expected = IllegalArgumentException::class) fun invalid_destination_rejected() {
        Destination("Invalid", 91.0, 0.0)
    }
    @Test fun outside_boundary_waits_then_approach_rings() {
        val engine = JourneyEngine()
        engine.start(destination, 5000.0)
        val outside = Math.toDegrees(5001.0 / 6_371_000.0)
        val inside = Math.toDegrees(4999.0 / 6_371_000.0)
        assertEquals(TripState.TRACKING, engine.accept(Fix(0.0, outside, 5f, 10), 10).state)
        assertEquals(TripState.ALARM_TRIGGERED, engine.accept(Fix(0.0, inside, 5f, 20), 20).state)
        assertEquals(TripState.ALARM_TRIGGERED, engine.accept(Fix(0.0, outside, 5f, 30), 30).state)
    }
    @Test fun duplicate_timestamp_cannot_move_inside() {
        val engine = JourneyEngine()
        engine.start(destination, 5000.0)
        engine.accept(Fix(1.0, 0.0, 5f, 10), 10)
        assertEquals(TripState.TRACKING, engine.accept(Fix(0.0, 0.0, 5f, 10), 10).state)
    }
    @Test fun fresh_fix_after_signal_loss_triggers_once() {
        val engine = JourneyEngine()
        engine.start(destination, 5000.0)
        engine.unavailable("Lost")
        assertEquals(TripState.ALARM_TRIGGERED, engine.accept(Fix(0.0, 0.0, 5f, 10), 10).state)
        engine.unavailable("Lost again")
        assertEquals(TripState.ALARM_TRIGGERED, engine.journey.state)
        engine.cancel()
        assertEquals(TripState.CANCELLED, engine.journey.state)
    }
    @Test(expected = IllegalStateException::class) fun second_active_journey_rejected() {
        val engine = JourneyEngine()
        engine.start(destination, 5000.0)
        engine.start(destination, 5000.0)
    }
    @Test fun boundary_cadence_overrides_far_destination_band() {
        assertEquals(5000L, updateIntervalMillis(21000.0, 20000.0))
        assertEquals(60000L, updateIntervalMillis(100000.0, 5000.0))
    }
    @Test fun saver_slows_far_checks_but_preserves_approach_checks() {
        assertEquals(120000L, updateIntervalMillis(50000.0, 5000.0, CheckMode.SAVER))
        assertEquals(60000L, updateIntervalMillis(30001.0, 20000.0, CheckMode.SAVER))
        assertEquals(30000L, updateIntervalMillis(16000.0, 5000.0, CheckMode.SAVER))
        assertEquals(15000L, updateIntervalMillis(50000.0, 5000.0, CheckMode.FREQUENT))
        CheckMode.entries.forEach {
            assertEquals(5000L, updateIntervalMillis(30000.0, 20000.0, it))
        }
    }
}
