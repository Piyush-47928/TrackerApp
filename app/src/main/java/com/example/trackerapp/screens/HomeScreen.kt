package com.example.trackerapp.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.trackerapp.components.StatusCard
import com.example.trackerapp.components.TrackerButton

@Composable
fun HomeScreen(
    userName: String,
    isTracking: Boolean,
    latitude: Double?,
    longitude: Double?,
    battery: Int?,
    onStart: () -> Unit,
    onStop: () -> Unit,
    onHistory: () -> Unit,
    onSettings: () -> Unit,
    onSos: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp)
    ) {
        Text("Hello, $userName 👋", style = MaterialTheme.typography.headlineSmall)
        Spacer(Modifier.height(16.dp))

        StatusCard(
            latitude = latitude?.let { "%.5f".format(it) } ?: "---",
            longitude = longitude?.let { "%.5f".format(it) } ?: "---",
            status = if (isTracking) "ON" else "OFF",
            battery = battery?.let { "$it%" } ?: "---"
        )

        Spacer(Modifier.height(20.dp))
        TrackerButton("Start Tracking", onClick = onStart, enabled = !isTracking)
        Spacer(Modifier.height(8.dp))
        TrackerButton("Stop Tracking", onClick = onStop, enabled = isTracking)
        Spacer(Modifier.height(8.dp))
        TrackerButton("History", onClick = onHistory)
        Spacer(Modifier.height(8.dp))
        TrackerButton("Settings", onClick = onSettings)
        Spacer(Modifier.height(8.dp))
        TrackerButton("SOS", onClick = onSos, isDanger = true)
    }
}
