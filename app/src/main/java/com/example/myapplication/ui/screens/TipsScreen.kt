package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

data class Tip(val title: String, val description: String)

val waterSavingTips = listOf(
    Tip("Check for Leaks", "A small drip can waste up to 20 liters of water per day."),
    Tip("Use a Mulch", "Mulching your garden reduces evaporation from the soil."),
    Tip("Shorten Showers", "Reducing shower time by 2 minutes can save 30 liters of water."),
    Tip("Bucket Wash Cars", "Using a bucket instead of a hose saves over 100 liters per wash."),
    Tip("Greywater Recycling", "Use wastewater from washing machines to water your plants."),
    Tip("Install Aerators", "Aerators on taps reduce water flow without losing pressure.")
)

@Composable
fun TipsScreen() {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Water Saving Tips",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        items(waterSavingTips) { tip ->
            OutlinedCard(
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Info,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(32.dp)
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column {
                        Text(
                            text = tip.title,
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = tip.description,
                            style = MaterialTheme.typography.bodyMedium
                        )
                    }
                }
            }
        }
    }
}
