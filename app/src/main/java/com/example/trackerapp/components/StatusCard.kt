package com.example.trackerapp.components

import androidx.compose.foundation.layout.*
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp


@Composable
fun StatusCard(

    latitude: String,
    longitude: String,
    status: String,
    battery: String
) {
    Card(


        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp)
    )
    {
        Column(
            modifier = Modifier.padding(16.dp)
        ) {
            Text("📍 Tracker Status")

            Spacer(modifier = Modifier.height(16.dp))
            Text("Latitude : $latitude")
            Text("Longitude : $longitude")
            Text("Status : $status")
            Text("Battery : $battery ")
        }
    }
}
