package com.jalsanchay.tracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jalsanchay.tracker.ui.components.*
import com.jalsanchay.tracker.ui.theme.*
import com.jalsanchay.tracker.viewmodel.MainViewModel

@Composable
fun DashboardScreen(
    viewModel: MainViewModel,
    onNavigateToCalculate: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {}
) {
    val settings by viewModel.userPreferences.collectAsState(initial = null)
    val records by viewModel.rainfallRecords.collectAsState(initial = emptyList())
    val aqi by viewModel.aqi.collectAsState()
    val rainfallToday by viewModel.rainfallToday.collectAsState()
    val currentLevel by viewModel.currentTankLevel.collectAsState()
    
    var manualRainfall by remember { mutableStateOf("") }
    
    // Optimized calculations with remember/derivedStateOf
    val totalSaved by remember(records) {
        derivedStateOf { records.sumOf { it.litersSaved.toDouble() }.toFloat() }
    }
    
    val totalRainfall by remember(records) {
        derivedStateOf { records.sumOf { it.amountMm.toDouble() }.toFloat() }
    }
    
    val percentage by remember(currentLevel, settings) {
        derivedStateOf {
            val capacity = settings?.tankCapacityLiters ?: 0f
            if (capacity > 0) currentLevel / capacity else 0f
        }
    }

    PremiumBackground {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 24.dp)
        ) {
            // Header
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                             Surface(
                                modifier = Modifier.size(40.dp),
                                shape = MaterialTheme.shapes.small,
                                color = NeonCyan.copy(alpha = 0.2f)
                             ) {
                                 Box(contentAlignment = Alignment.Center) {
                                     Text("💧", fontSize = 20.sp)
                                 }
                             }
                             Spacer(modifier = Modifier.width(12.dp))
                             Column {
                                 Text(
                                    text = "Jal-Sanchay",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = NeonCyan
                                 )
                                 Text(
                                    text = "Water Harvesting Tracker",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextTertiary
                                 )
                             }
                        }
                    }
                    Row {
                        IconButton(onClick = {}) {
                            Icon(Icons.Default.Notifications, null, tint = WarningOrange)
                        }
                        IconButton(onClick = onNavigateToProfile) {
                            Icon(Icons.Default.Person, null, tint = TextSecondary)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            // Greeting
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "Good Morning, ${settings?.userName ?: "User"}",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(text = "🌿", fontSize = 20.sp)
                        }
                        Text(
                            text = "Thursday, 15 May 2026 • Bengaluru",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextTertiary
                        )
                    }
                    NeonBadge(text = "Synced")
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            // Weather & AQI Row
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    GlassCard(modifier = Modifier.weight(1f)) {
                        Text("AQI INDEX", style = MaterialTheme.typography.labelMedium)
                        Text(
                            aqi?.toString() ?: "--",
                            style = MaterialTheme.typography.headlineLarge,
                            color = NeonGreen
                        )
                        Text("Air Quality Index", style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.height(8.dp))
                        val aqiStatus = when(aqi) {
                            1 -> "Good"
                            2 -> "Fair"
                            3 -> "Moderate"
                            4 -> "Poor"
                            5 -> "Very Poor"
                            else -> "N/A"
                        }
                        NeonBadge(text = aqiStatus, color = if (aqi != null && aqi!! <= 2) NeonGreen else WarningOrange)
                    }
                    GlassCard(modifier = Modifier.weight(1f)) {
                        Text("RAINFALL TODAY", style = MaterialTheme.typography.labelMedium)
                        Text(
                            rainfallToday?.toString() ?: "--",
                            style = MaterialTheme.typography.headlineLarge,
                            color = NeonCyan
                        )
                        Text("mm • Auto-fetched", style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.height(8.dp))
                        NeonBadge(text = if (rainfallToday != null && rainfallToday!! > 0) "Raining" else "Clear", color = NeonCyan)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Manual Input Section
            item {
                Surface(
                    color = GlassWhite,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, GlassBorder, MaterialTheme.shapes.medium)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("🌧️", fontSize = 16.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(modifier = Modifier.weight(1f)) {
                            if (manualRainfall.isEmpty()) {
                                Text(
                                    "Enter manual rainfall (mm)",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextTertiary
                                )
                            }
                            BasicTextField(
                                value = manualRainfall,
                                onValueChange = { manualRainfall = it },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                textStyle = MaterialTheme.typography.bodyMedium.copy(color = TextPrimary),
                                cursorBrush = SolidColor(NeonCyan),
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                        IconButton(
                            onClick = {
                                val amount = manualRainfall.toFloatOrNull() ?: 0f
                                if (amount > 0 && settings != null) {
                                    val efficiency = when(settings?.surfaceType) {
                                        "Tile" -> 0.70f
                                        "RCC" -> 0.85f
                                        "Metal" -> 0.90f
                                        "Green" -> 0.60f
                                        else -> 0.85f
                                    }
                                    viewModel.addRainfall(
                                        amountMm = amount,
                                        area = settings!!.roofAreaSqm,
                                        efficiency = efficiency,
                                        capacity = settings!!.tankCapacityLiters,
                                        surfaceType = settings!!.surfaceType
                                    )
                                    manualRainfall = ""
                                }
                            },
                            enabled = manualRainfall.isNotEmpty()
                        ) {
                            Icon(Icons.Default.Add, "Add", tint = NeonCyan)
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            // Storage Tank Section
            item {
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Top
                    ) {
                        Column {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("💧", fontSize = 18.sp)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    "Storage Tank",
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                "${settings?.tankCapacityLiters?.toInt() ?: 0} L capacity • Filling",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextTertiary
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                             Text(
                                text = "${(percentage * 100).toInt()}%",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = NeonCyan
                             )
                             Text(
                                text = "${currentLevel.toInt()} L",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextTertiary
                             )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    WaterTank(
                        percentage = percentage,
                        currentLiters = currentLevel,
                        capacityLiters = settings?.tankCapacityLiters ?: 1f,
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MiniStatCard(label = "ROOF AREA", value = "${settings?.roofAreaSqm?.toInt() ?: 0} m²", color = NeonCyan, modifier = Modifier.weight(1f))
                        MiniStatCard(label = "TOTAL SAVED", value = "${totalSaved.toInt()} L", color = ElectricBlue, modifier = Modifier.weight(1f))
                        MiniStatCard(label = "SURFACE", value = settings?.surfaceType ?: "RCC", color = NeonGreen, modifier = Modifier.weight(1f))
                    }
                }
                Spacer(modifier = Modifier.height(32.dp))
            }

            // Eco Dashboard Title
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("🌱", fontSize = 20.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Eco Dashboard",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    TextButton(onClick = {}) {
                        Text("See All", color = NeonCyan)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }
            
            item {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        SummaryCard(
                            icon = "💧",
                            label = "Harvested",
                            value = "${totalSaved.toInt()} L",
                            modifier = Modifier.weight(1f)
                        )
                        SummaryCard(
                            icon = "🌧️",
                            label = "Total Rain",
                            value = "${totalRainfall.toInt()} mm",
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        SummaryCard(
                            icon = "🛢️",
                            label = "Fill Percent",
                            value = "${(percentage * 100).toInt()}%",
                            modifier = Modifier.weight(1f)
                        )
                        SummaryCard(
                            icon = "🛡️",
                            label = "AQI Status",
                            value = when(aqi) {
                                1 -> "Good"
                                2 -> "Fair"
                                3 -> "Moderate"
                                4 -> "Poor"
                                5 -> "Very Poor"
                                else -> "--"
                            },
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SummaryCard(icon: String, label: String, value: String, modifier: Modifier = Modifier) {
    GlassCard(modifier = modifier) {
        Text(icon, fontSize = 24.sp)
        Spacer(modifier = Modifier.height(8.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = TextTertiary)
        Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = TextPrimary)
    }
}

@Composable
fun MiniStatCard(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Surface(
        color = color.copy(alpha = 0.05f),
        shape = MaterialTheme.shapes.medium,
        modifier = modifier.border(0.5.dp, GlassBorder, MaterialTheme.shapes.medium)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, fontSize = 8.sp)
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = color
            )
        }
    }
}
