package com.stationping.app.service

import android.Manifest
import android.app.*
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ServiceInfo
import android.os.*
import androidx.core.app.NotificationCompat
import androidx.core.content.ContextCompat
import com.google.android.gms.location.*
import com.stationping.app.BuildConfig
import com.stationping.app.MainActivity
import com.stationping.app.R
import com.stationping.app.alarm.AlarmPlayer
import com.stationping.app.data.AppStore
import com.stationping.app.journey.*
import kotlinx.coroutines.*
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.*

object JourneySession {
    val state = MutableStateFlow(Journey())
    val running = MutableStateFlow(false)
    var simulationLatitude: Double? = null
    var simulationLongitude: Double? = null
    var simulationReturn = false
}

class JourneyService : Service() {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Main.immediate)
    private val events = Channel<suspend () -> Unit>(Channel.UNLIMITED)
    private val engine = JourneyEngine()
    private lateinit var store: AppStore
    private lateinit var alarm: AlarmPlayer
    private lateinit var client: FusedLocationProviderClient
    private var checkMode = CheckMode.BALANCED
    private var lastInterval = 0L
    private var startedAt = 0L
    private var simulation: Job? = null
    private var stopping = false
    private val callback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            result.locations.forEach { location ->
                val fix = Fix(location.latitude, location.longitude, location.accuracy, location.elapsedRealtimeNanos / 1_000_000)
                events.trySend { processFix(fix) }
            }
        }
        override fun onLocationAvailability(availability: LocationAvailability) {
            if (!availability.isLocationAvailable) events.trySend {
                publish(engine.unavailable("Location signal unavailable"))
            }
        }
    }

    override fun onCreate() {
        super.onCreate()
        store = AppStore(this)
        alarm = AlarmPlayer(this)
        client = LocationServices.getFusedLocationProviderClient(this)
        val manager = getSystemService(NotificationManager::class.java)
        manager.createNotificationChannel(NotificationChannel("journey", "Active journey", NotificationManager.IMPORTANCE_LOW))
        manager.createNotificationChannel(NotificationChannel("alarm", "Arrival alarm", NotificationManager.IMPORTANCE_HIGH).apply {
            setSound(null, null)
        })
        scope.launch {
            store.preferences.map { it.checkMode }.distinctUntilChanged().collect { mode ->
                events.send {
                    checkMode = mode
                    val trip = engine.journey
                    if (!stopping && trip.state == TripState.TRACKING && !trip.simulated && trip.distanceMeters != null) {
                        requestLocations(updateIntervalMillis(trip.distanceMeters, trip.radiusMeters, mode))
                    }
                }
            }
        }
        scope.launch { for (event in events) {
            try { event() } catch (error: Exception) {
                if (error is CancellationException) throw error
                publish(engine.interrupt("Tracking interrupted. Open the app to restart."))
                finish()
            }
        } }
        scope.launch {
            while (isActive) {
                delay(5000)
                events.send {
                    if (engine.journey.monitoring) {
                        val last = engine.journey.fix?.elapsedMillis ?: startedAt
                        // Account for the requested cadence while keeping alarm evaluation strict.
                        if (SystemClock.elapsedRealtime() - last > maxOf(30_000, lastInterval * 2)) {
                            publish(engine.unavailable("Waiting for a fresh, accurate location"))
                        }
                    }
                }
            }
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        when (intent?.action) {
            "START" -> {
                if (!JourneySession.running.value && !stopping) {
                    try {
                        startForeground(1, notification("Finding your location"), ServiceInfo.FOREGROUND_SERVICE_TYPE_LOCATION)
                        JourneySession.running.value = true
                        events.trySend { begin(intent) }
                    } catch (_: Exception) {
                        JourneySession.state.value = Journey(message = "Location permission or service access is unavailable.", state = TripState.INTERRUPTED)
                        stopSelf()
                    }
                }
            }
            "CANCEL" -> events.trySend { publish(engine.cancel()); store.setActive(false); finish() }
            "STOP" -> events.trySend { publish(engine.dismiss()); store.setActive(false); finish() }
            else -> stopSelf()
        }
        return START_NOT_STICKY
    }

    private suspend fun begin(intent: Intent) {
        val destination = Destination(intent.getStringExtra("name") ?: "Destination",
            intent.getDoubleExtra("lat", Double.NaN), intent.getDoubleExtra("lon", Double.NaN),
            intent.getStringExtra("code").orEmpty())
        val simulated = BuildConfig.DEBUG && intent.getBooleanExtra("simulate", false)
        startedAt = SystemClock.elapsedRealtime()
        publish(engine.start(destination, intent.getDoubleExtra("radius", 5000.0), simulated))
        store.setActive(true)
        store.remember(destination)
        if (simulated) {
            val speed = intent.getDoubleExtra("speed", 600.0).coerceIn(1.0, 2000.0)
            val accuracy = intent.getFloatExtra("accuracy", 18f)
            val outage = intent.getBooleanExtra("outage", false)
            simulation = scope.launch {
                val startLat = intent.getDoubleExtra("startLat", (destination.latitude + Math.toDegrees(12000.0 / 6_371_000.0)).coerceIn(-90.0, 90.0))
                val startLon = intent.getDoubleExtra("startLon", destination.longitude)
                val total = distanceMeters(startLat, startLon, destination.latitude, destination.longitude)
                var travelled = 0.0
                var tick = 0
                val returnTrip = intent.getBooleanExtra("returnTrip", false)
                while (isActive && engine.journey.monitoring) {
                    if (!(outage && tick in 3..42)) {
                        val fraction = if (total == 0.0) 1.0 else (travelled / total).coerceIn(0.0, if (returnTrip) 2.0 else 1.0)
                        val approach = if (fraction > 1.0) 2.0 - fraction else fraction
                        val lat = startLat + (destination.latitude - startLat) * approach
                        val lon = startLon + (destination.longitude - startLon) * approach
                        events.send { processFix(Fix(lat, lon, accuracy, SystemClock.elapsedRealtime())) }
                    }
                    delay(1000)
                    travelled += speed
                    tick++
                }
            }
        } else requestLocations(5000)
    }

    private suspend fun processFix(fix: Fix) {
        val previous = engine.journey.state
        val journey = engine.accept(fix, SystemClock.elapsedRealtime())
        publish(journey)
        if (journey.state == TripState.ALARM_TRIGGERED && previous != TripState.ALARM_TRIGGERED) {
            client.removeLocationUpdates(callback)
            simulation?.cancel()
            store.setActive(true)
            startForeground(1, notification("Approaching your destination", true),
                ServiceInfo.FOREGROUND_SERVICE_TYPE_MEDIA_PLAYBACK)
            val preferences = store.preferences.first()
            val audioStarted = alarm.start(preferences.sound, preferences.vibration) {
                JourneySession.state.value = engine.journey.copy(message = "Alarm audio could not play. Check sound settings.")
            }
            if (!audioStarted) {
                JourneySession.state.value = journey.copy(message = "Audio unavailable. Check alarm volume and audio settings.")
            }
        } else if (journey.monitoring && !journey.simulated && journey.distanceMeters != null) {
            requestLocations(updateIntervalMillis(journey.distanceMeters, journey.radiusMeters, checkMode))
        }
    }

    @Suppress("MissingPermission")
    private fun requestLocations(interval: Long) {
        if (interval == lastInterval) return
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            publish(engine.interrupt("Precise location permission is required."))
            finish()
            return
        }
        lastInterval = interval
        client.removeLocationUpdates(callback)
        client.requestLocationUpdates(LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, interval)
            .setMinUpdateIntervalMillis(if (interval <= 5000) 2000 else interval / 2).setMaxUpdateDelayMillis(0).build(), callback, Looper.getMainLooper())
            .addOnFailureListener { events.trySend {
                if (engine.journey.monitoring && !stopping && lastInterval == interval) {
                    publish(engine.interrupt("Location tracking could not start."))
                    finish()
                }
            } }
    }

    private fun publish(journey: Journey) {
        JourneySession.state.value = journey
        if (JourneySession.running.value) {
            val text = when (journey.state) {
                TripState.ALARM_TRIGGERED -> "Approaching " + journey.destination?.displayName
                TripState.TRACKING -> "%.1f km to %s".format((journey.distanceMeters ?: 0.0) / 1000, journey.destination?.displayName)
                TripState.LOCATION_UNAVAILABLE -> "Waiting for a fresh location"
                else -> "Finding your location"
            }
            getSystemService(NotificationManager::class.java).notify(1, notification(text, journey.state == TripState.ALARM_TRIGGERED))
        }
    }

    private fun notification(text: String, ringing: Boolean = false): Notification {
        val open = PendingIntent.getActivity(this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        val action = PendingIntent.getService(this, if (ringing) 2 else 1,
            Intent(this, JourneyService::class.java).setAction(if (ringing) "STOP" else "CANCEL"),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
        return NotificationCompat.Builder(this, if (ringing) "alarm" else "journey")
            .setSmallIcon(R.drawable.ic_stationping).setContentTitle("StationPing").setContentText(text)
            .setContentIntent(open).setOngoing(true).setOnlyAlertOnce(true)
            .setCategory(if (ringing) NotificationCompat.CATEGORY_ALARM else NotificationCompat.CATEGORY_SERVICE)
            .addAction(0, if (ringing) "Stop alarm" else "Cancel journey", action).build()
    }

    private fun finish() {
        stopping = true
        alarm.stop()
        simulation?.cancel()
        client.removeLocationUpdates(callback)
        stopForeground(STOP_FOREGROUND_REMOVE)
        stopSelf()
    }
    override fun onDestroy() {
        if (engine.journey.active) JourneySession.state.value = engine.interrupt("Journey interrupted. Restart when ready.")
        alarm.stop()
        client.removeLocationUpdates(callback)
        JourneySession.running.value = false
        scope.cancel()
        super.onDestroy()
    }
    override fun onBind(intent: Intent?) = null
}
