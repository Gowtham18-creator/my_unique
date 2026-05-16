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
fun SetupScreen(viewModel: MainViewModel) {
    val userPrefs by viewModel.userPreferences.collectAsState(initial = null)
    var roofArea by remember { mutableStateOf("") }
    var tankCapacity by remember { mutableStateOf("") }

    LaunchedEffect(userPrefs) {
        userPrefs?.let {
            roofArea = it.roofAreaSqm.toString()
            tankCapacity = it.tankCapacityLiters.toString()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Initial Setup",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.primary
        )
        
        Text(
            text = "Configure your rainwater harvesting system details to get accurate calculations.",
            style = MaterialTheme.typography.bodyMedium
        )

        OutlinedTextField(
            value = roofArea,
            onValueChange = { roofArea = it },
            label = { Text("Roof Area (sq. meters)") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        OutlinedTextField(
            value = tankCapacity,
            onValueChange = { tankCapacity = it },
            label = { Text("Tank Capacity (liters)") },
            modifier = Modifier.fillMaxWidth(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
        )

        Button(
            onClick = {
                val area = roofArea.toFloatOrNull() ?: 0f
                val capacity = tankCapacity.toFloatOrNull() ?: 0f
                viewModel.saveUserPreferences(
                    name = userPrefs?.userName ?: "User",
                    area = area,
                    capacity = capacity,
                    type = userPrefs?.surfaceType ?: "RCC"
                )
            },
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.medium
        ) {
            Text("Save Settings")
        }
        
        if (userPrefs != null && userPrefs!!.roofAreaSqm > 0) {
            Text(
                text = "Settings saved successfully!",
                color = MaterialTheme.colorScheme.primary,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}
