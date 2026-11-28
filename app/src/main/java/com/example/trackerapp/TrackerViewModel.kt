package com.example.trackerapp

import android.annotation.SuppressLint
import android.app.Application
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.BatteryManager
import android.os.Bundle
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** One saved point in the tracking history. */
data class TrackPoint(
    val time: Long,
    val latitude: Double,
    val longitude: Double,
    val battery: Int,
    val isSos: Boolean = false
) {
    val timeLabel: String
        get() = SimpleDateFormat("dd MMM yyyy, HH:mm:ss", Locale.getDefault()).format(Date(time))
}

/**
 * Holds all app state (login, tracking status, latest position, battery, history)
 * and owns the platform LocationManager listener.
 */
class TrackerViewModel(app: Application) : AndroidViewModel(app) {

    var userName by mutableStateOf("")
        private set
    var isLoggedIn by mutableStateOf(false)
        private set
    var isTracking by mutableStateOf(false)
        private set
    var latitude by mutableStateOf<Double?>(null)
        private set
    var longitude by mutableStateOf<Double?>(null)
        private set
    var battery by mutableStateOf<Int?>(null)
        private set
    /** Minimum time between location updates, in seconds. */
    var intervalSeconds by mutableStateOf(5)
        private set

    val history = mutableStateListOf<TrackPoint>()

    private val locationManager =
        app.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    private val listener = object : LocationListener {
        override fun onLocationChanged(location: Location) = onNewLocation(location)
        @Deprecated("Deprecated in Java")
        override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
        override fun onProviderEnabled(provider: String) {}
        override fun onProviderDisabled(provider: String) {}
    }

    fun login(name: String) {
        userName = name.trim()
        isLoggedIn = userName.isNotEmpty()
    }

    fun logout() {
        stopTracking()
        isLoggedIn = false
        userName = ""
    }

    fun setInterval(seconds: Int) {
        intervalSeconds = seconds
        if (isTracking) { // restart with the new interval
            stopTracking()
            startTracking()
        }
    }

    fun clearHistory() = history.clear()

    /** Caller must have location permission granted. */
    @SuppressLint("MissingPermission")
    fun startTracking() {
        if (isTracking) return
        refreshBattery()
        var started = false
        for (provider in listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)) {
            try {
                if (locationManager.isProviderEnabled(provider)) {
                    locationManager.requestLocationUpdates(
                        provider, intervalSeconds * 1000L, 0f, listener
                    )
                    locationManager.getLastKnownLocation(provider)?.let { onNewLocation(it) }
                    started = true
                }
            } catch (_: SecurityException) {
            } catch (_: IllegalArgumentException) {
            }
        }
        isTracking = started
    }

    fun stopTracking() {
        try {
            locationManager.removeUpdates(listener)
        } catch (_: SecurityException) {
        }
        isTracking = false
    }

    /** Records an SOS entry with the latest known position and returns text to share. */
    fun triggerSos(): String {
        refreshBattery()
        val lat = latitude
        val lon = longitude
        if (lat != null && lon != null) {
            history.add(0, TrackPoint(System.currentTimeMillis(), lat, lon, battery ?: -1, true))
        }
        val who = userName.ifEmpty { "A TrackerApp user" }
        return if (lat != null && lon != null) {
            "SOS! $who needs help. Last location: https://maps.google.com/?q=$lat,$lon"
        } else {
            "SOS! $who needs help. Location is not available yet."
        }
    }

    fun refreshBattery() {
        val intent: Intent? = getApplication<Application>()
            .registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = intent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = intent?.getIntExtra(BatteryManager.EXTRA_SCALE, -1) ?: -1
        if (level >= 0 && scale > 0) battery = level * 100 / scale
    }

    private fun onNewLocation(location: Location) {
        latitude = location.latitude
        longitude = location.longitude
        refreshBattery()
        history.add(
            0,
            TrackPoint(System.currentTimeMillis(), location.latitude, location.longitude, battery ?: -1)
        )
        if (history.size > 500) history.removeAt(history.lastIndex)
    }

    override fun onCleared() {
        stopTracking()
    }
}
