package com.stationping.app

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import com.stationping.app.journey.*
import com.stationping.app.service.*
import com.stationping.app.ui.StationPingApp

class MainActivity : ComponentActivity() {
    private var pending: Intent? = null
    private val permissions = registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED) {
            pending?.let { launch(it) }
        } else {
            JourneySession.state.value = Journey(state = TripState.INTERRUPTED,
                message = "Allow precise location to monitor your journey. You can change this in Settings.")
        }
        pending = null
    }
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        @Suppress("DEPRECATION")
        pending = savedInstanceState?.getParcelable("pendingJourney")
        enableEdgeToEdge()
        setContent { StationPingApp { destination, radius, simulate, speed, accuracy, outage, backup ->
            start(destination, radius, simulate, speed, accuracy, outage, backup)
        } }
    }
    override fun onSaveInstanceState(outState: Bundle) {
        outState.putParcelable("pendingJourney", pending)
        super.onSaveInstanceState(outState)
    }
    private fun start(destination: Destination, radius: Int, simulate: Boolean, speed: Double, accuracy: Float, outage: Boolean, backup: Long) {
        val intent = Intent(this, JourneyService::class.java).setAction("START")
            .putExtra("code", destination.code).putExtra("name", destination.name).putExtra("lat", destination.latitude).putExtra("lon", destination.longitude)
            .putExtra("radius", radius * 1000.0).putExtra("simulate", simulate)
            .putExtra("backup", backup).putExtra("speed", speed).putExtra("accuracy", accuracy).putExtra("outage", outage)
        if (simulate && BuildConfig.DEBUG) {
            JourneySession.simulationLatitude?.let { intent.putExtra("startLat", it) }
            JourneySession.simulationLongitude?.let { intent.putExtra("startLon", it) }
            intent.putExtra("returnTrip", JourneySession.simulationReturn)
        }
        val requested = mutableListOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION)
        if (Build.VERSION.SDK_INT >= 33) requested.add(Manifest.permission.POST_NOTIFICATIONS)
        if (requested.any { ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED }) {
            pending = intent
            permissions.launch(requested.toTypedArray())
        } else launch(intent)
    }
    private fun launch(intent: Intent) {
        try { ContextCompat.startForegroundService(this, intent) }
        catch (_: RuntimeException) {
            JourneySession.state.value = Journey(state = TripState.INTERRUPTED,
                message = "Tracking could not start. Check location permissions and try again.")
        }
    }
}
