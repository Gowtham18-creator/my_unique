package com.example.myapplication.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import com.example.myapplication.ui.components.*
import com.example.myapplication.ui.theme.*
import com.example.myapplication.viewmodel.MainViewModel

@Composable
fun DashboardScreen(
    viewModel: MainViewModel,
    onNavigateToCalculate: () -> Unit = {},
    onNavigateToProfile: () -> Unit = {}
) {
    val settings by viewModel.userPreferences.collectAsState(initial = null)
    val currentLevel = viewModel.currentTankLevel.value
    val percentage = if ((settings?.tankCapacityLiters ?: 0f) > 0) currentLevel / settings!!.tankCapacityLiters else 0f

    PremiumBackground {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize(),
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
                                text = "Good Morning, ${settings?.userName ?: "Arjun"}",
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
                            "42",
                            style = MaterialTheme.typography.headlineLarge,
                            color = NeonGreen
                        )
                        Text("Air Quality Index", style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.height(8.dp))
                        NeonBadge(text = "Good", color = NeonGreen)
                    }
                    GlassCard(modifier = Modifier.weight(1f)) {
                        Text("RAINFALL TODAY", style = MaterialTheme.typography.labelMedium)
                        Text(
                            "18.4",
                            style = MaterialTheme.typography.headlineLarge,
                            color = NeonCyan
                        )
                        Text("mm • Auto-fetched", style = MaterialTheme.typography.bodySmall)
                        Spacer(modifier = Modifier.height(8.dp))
                        NeonBadge(text = "Partly Cloudy", color = WarningOrange)
                    }
                }
                Spacer(modifier = Modifier.height(16.dp))
            }

            // Manual Override Button
            item {
                Surface(
                    onClick = onNavigateToCalculate,
                    color = GlassWhite,
                    shape = MaterialTheme.shapes.medium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, GlassBorder, MaterialTheme.shapes.medium)
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("✏️", fontSize = 16.sp)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                "Tap to enter rainfall manually",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }
                        Text(
                            "Override →",
                            style = MaterialTheme.typography.labelLarge,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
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
                                "5,000 L capacity • Filling",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextTertiary
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                             Text(
                                text = "72%",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Bold,
                                color = NeonCyan
                             )
                             Text(
                                text = "3,600 L",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextTertiary
                             )
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    WaterTank(
                        percentage = 0.72f,
                        currentLiters = 3600f,
                        capacityLiters = 5000f,
                        modifier = Modifier.fillMaxWidth()
                    )
                    
                    Spacer(modifier = Modifier.height(24.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MiniStatCard(label = "ROOF AREA", value = "${settings?.roofAreaSqm?.toInt() ?: 0} m²", color = NeonCyan, modifier = Modifier.weight(1f))
                        MiniStatCard(label = "CALCULATED", value = "1,987 L", color = ElectricBlue, modifier = Modifier.weight(1f))
                        MiniStatCard(label = "RUNOFF COEFF", value = settings?.surfaceType ?: "0.85", color = NeonGreen, modifier = Modifier.weight(1f))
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
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    GlassCard(modifier = Modifier.weight(1f).height(120.dp)) {
                        Text("💧", fontSize = 24.sp)
                    }
                    GlassCard(modifier = Modifier.weight(1f).height(120.dp)) {
                        Text("🏗️", fontSize = 24.sp)
                    }
                }
            }
        }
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
