package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.myapplication.viewmodel.MainViewModel

@Composable
fun RainfallEntryScreen(viewModel: MainViewModel) {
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
                if (amount > 0) {
                    viewModel.addRainfall(amount)
                    rainfallAmount = ""
                    showSuccess = true
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Calculate & Add")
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
