package com.jalsanchay.tracker.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.jalsanchay.tracker.viewmodel.MainViewModel

@Composable
fun RainfallEntryScreen(viewModel: MainViewModel) {
    val userPrefs by viewModel.userPreferences.collectAsState(initial = null)
    var rainfallAmount by remember { mutableStateOf("") }
    var showSuccess by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Enter Rainfall",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )

        Text(
            text = "Input the rainfall amount measured today to calculate your water savings.",
            style = MaterialTheme.typography.bodyMedium
        )

        OutlinedTextField(
            value = rainfallAmount,
            onValueChange = { 
                rainfallAmount = it
                showSuccess = false 
            },
            label = { Text("Rainfall (mm)") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        Button(
            onClick = {
                val amount = rainfallAmount.toFloatOrNull() ?: 0f
                if (amount > 0 && userPrefs != null) {
                    val prefs = userPrefs!!
                    val efficiency = when(prefs.surfaceType) {
                        "Tile" -> 0.70f
                        "RCC" -> 0.85f
                        "Metal" -> 0.90f
                        "Green" -> 0.60f
                        else -> 0.85f
                    }
                    viewModel.addRainfall(
                        amountMm = amount,
                        area = prefs.roofAreaSqm,
                        efficiency = efficiency,
                        capacity = prefs.tankCapacityLiters,
                        surfaceType = prefs.surfaceType
                    )
                    rainfallAmount = ""
                    showSuccess = true
                }
            },
            enabled = userPrefs != null,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Calculate & Add")
        }

        if (userPrefs == null) {
            Text(
                text = "Please set up your profile (roof area, tank capacity) before adding rainfall data.",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall
            )
        }

        if (showSuccess) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = "Data added! Check your dashboard for the updated water level.",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}
