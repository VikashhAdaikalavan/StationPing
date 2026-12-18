package com.stationping.app.journey

import kotlin.math.*

data class Destination(val name: String, val latitude: Double, val longitude: Double, val code: String = "") {
    val displayName: String
        get() = if (code.isBlank() || code.startsWith("Bus area")) name else "$code · $name"

    init {
        require(name.isNotBlank())
        require(validCoordinates(latitude, longitude))
    }
}

fun validCoordinates(latitude: Double, longitude: Double) =
    latitude.isFinite() && longitude.isFinite() && latitude in -90.0..90.0 && longitude in -180.0..180.0

fun distanceMeters(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Double {
    require(validCoordinates(lat1, lon1) && validCoordinates(lat2, lon2))
    val latitudeDelta = Math.toRadians(lat2 - lat1)
    val longitudeDelta = Math.toRadians(lon2 - lon1)
    val a = sin(latitudeDelta / 2).pow(2) +
        cos(Math.toRadians(lat1)) * cos(Math.toRadians(lat2)) * sin(longitudeDelta / 2).pow(2)
    return 6_371_000.0 * 2 * asin(sqrt(a.coerceIn(0.0, 1.0)))
}

enum class TripState { IDLE, ACQUIRING_LOCATION, TRACKING, LOCATION_UNAVAILABLE, ALARM_TRIGGERED, COMPLETED, CANCELLED, INTERRUPTED }
data class Fix(val latitude: Double, val longitude: Double, val accuracyMeters: Float, val elapsedMillis: Long, val speedMps: Float? = null)
data class Journey(
    val state: TripState = TripState.IDLE,
    val destination: Destination? = null,
    val radiusMeters: Double = 5000.0,
    val distanceMeters: Double? = null,
    val initialDistanceMeters: Double? = null,
    val fix: Fix? = null,
    val message: String = "",
    val simulated: Boolean = false,
    val backupAt: Long = 0,
    val timed: Boolean = false
) {
    val monitoring get() = state in setOf(TripState.ACQUIRING_LOCATION, TripState.TRACKING, TripState.LOCATION_UNAVAILABLE)
    val active get() = monitoring || state == TripState.ALARM_TRIGGERED
}

class JourneyEngine {
    var journey = Journey()
        private set

    fun start(destination: Destination, radiusMeters: Double, simulated: Boolean = false, backupAt: Long = 0): Journey {
        require(radiusMeters in 1000.0..20000.0)
        check(!journey.active)
        journey = Journey(TripState.ACQUIRING_LOCATION, destination, radiusMeters, simulated = simulated, backupAt = backupAt)
        return journey
    }

    fun accept(fix: Fix, nowMillis: Long): Journey {
        if (!journey.monitoring) return journey
        if (!validCoordinates(fix.latitude, fix.longitude) || !fix.accuracyMeters.isFinite() ||
            fix.accuracyMeters < 0 || fix.accuracyMeters > 100 ||
            nowMillis - fix.elapsedMillis !in 0..30_000 ||
            fix.elapsedMillis <= (journey.fix?.elapsedMillis ?: -1)) return journey
        val destination = requireNotNull(journey.destination)
        val distance = distanceMeters(fix.latitude, fix.longitude, destination.latitude, destination.longitude)
        journey = journey.copy(
            state = if (distance <= journey.radiusMeters) TripState.ALARM_TRIGGERED else TripState.TRACKING,
            distanceMeters = distance,
            initialDistanceMeters = max(journey.initialDistanceMeters ?: distance, distance),
            fix = fix,
            message = ""
        )
        return journey
    }

    fun ring(timed: Boolean, distance: Double? = null): Journey {
        if (journey.monitoring) journey = journey.copy(
            state = TripState.ALARM_TRIGGERED, timed = timed, distanceMeters = distance, message = ""
        )
        return journey
    }

    fun unavailable(message: String): Journey {
        if (journey.monitoring) journey = journey.copy(state = TripState.LOCATION_UNAVAILABLE, message = message)
        return journey
    }

    fun cancel(): Journey {
        if (journey.active) journey = journey.copy(state = TripState.CANCELLED)
        return journey
    }

    fun dismiss(): Journey {
        if (journey.state == TripState.ALARM_TRIGGERED) journey = journey.copy(state = TripState.COMPLETED)
        return journey
    }

    fun interrupt(message: String): Journey {
        journey = journey.copy(state = TripState.INTERRUPTED, message = message)
        return journey
    }
}

enum class CheckMode(val label: String, val farSeconds: Long, val mediumSeconds: Long, val closeSeconds: Long) {
    FREQUENT("Frequent", 15, 10, 5),
    BALANCED("Balanced", 60, 30, 15),
    SAVER("Saver", 120, 60, 30)
}

fun updateIntervalMillis(distance: Double, radius: Double, mode: CheckMode = CheckMode.BALANCED, fix: Fix? = null): Long {
    val boundary = distance - radius
    if (boundary <= 10_000) return 5_000
    val interval = when {
        distance < 20_000 -> mode.closeSeconds * 1000
        distance < 50_000 -> mode.mediumSeconds * 1000
        else -> mode.farSeconds * 1000
    }
    val speed = fix?.speedMps
    return when {
        (fix?.accuracyMeters ?: 0f) > 60f || (speed ?: 0f) >= 30f -> maxOf(5000L, interval / 2)
        speed != null && speed in 0f..0.5f -> minOf(mode.farSeconds * 1000, interval * 2)
        else -> interval
    }
}

enum class SignalAction { OK, WAIT, RETRY, WARN }

fun signalAction(ageMillis: Long, interval: Long) = when {
    ageMillis >= interval + 300_000 -> SignalAction.WARN
    ageMillis >= interval + 120_000 -> SignalAction.RETRY
    ageMillis > maxOf(30_000, interval * 2) -> SignalAction.WAIT
    else -> SignalAction.OK
}
