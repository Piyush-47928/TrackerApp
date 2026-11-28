package com.example.trackerapp.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.trackerapp.components.TrackerButton

@Composable
fun SettingsScreen(
    intervalSeconds: Int,
    onIntervalChange: (Int) -> Unit,
    onClearHistory: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxSize().padding(20.dp)
    ) {
        Text("Update interval", style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(5, 15, 30, 60).forEach { s ->
                FilterChip(
                    selected = intervalSeconds == s,
                    onClick = { onIntervalChange(s) },
                    label = { Text("${s}s") }
                )
            }
        }
        Spacer(Modifier.height(24.dp))
        TrackerButton("Clear history", onClick = onClearHistory)
        Spacer(Modifier.height(8.dp))
        TrackerButton("Log out", onClick = onLogout)
        Spacer(Modifier.height(24.dp))
        Text("Version 1.0")
    }
}
