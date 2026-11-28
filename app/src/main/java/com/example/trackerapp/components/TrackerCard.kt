package com.example.trackerapp.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.trackerapp.TrackPoint

/** A single history row. */
@Composable
fun TrackerCard(point: TrackPoint, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(Modifier.padding(12.dp)) {
            Row {
                Text(
                    text = if (point.isSos) "🆘 SOS" else "📍 Location",
                    style = MaterialTheme.typography.titleSmall
                )
            }
            Text(point.timeLabel, style = MaterialTheme.typography.bodySmall)
            Text("Lat %.5f, Lon %.5f".format(point.latitude, point.longitude))
            if (point.battery >= 0) Text("Battery ${point.battery}%")
        }
    }
}
