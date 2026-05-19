package com.jalsanchay.tracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jalsanchay.tracker.ui.components.*
import com.jalsanchay.tracker.ui.theme.*
import com.jalsanchay.tracker.viewmodel.MainViewModel
import com.patrykandpatrick.vico.compose.axis.horizontal.rememberBottomAxis
import com.patrykandpatrick.vico.compose.axis.vertical.rememberStartAxis
import com.patrykandpatrick.vico.compose.chart.Chart
import com.patrykandpatrick.vico.compose.chart.column.columnChart
import com.patrykandpatrick.vico.compose.chart.line.lineChart
import com.patrykandpatrick.vico.core.axis.AxisPosition
import com.patrykandpatrick.vico.core.axis.formatter.AxisValueFormatter
import com.patrykandpatrick.vico.core.entry.entryModelOf
import com.patrykandpatrick.vico.core.entry.entryOf
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun AnalyticsScreen(viewModel: MainViewModel) {
    var selectedTab by remember { mutableStateOf("Weekly") }
    val tabs = listOf("Weekly", "Monthly", "Yearly")
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    
    val records by viewModel.rainfallRecords.collectAsState(initial = emptyList())
    val userPrefs by viewModel.userPreferences.collectAsState(initial = null)
    val tankLevel by viewModel.currentTankLevel.collectAsState()
    
    val filteredRecords = remember(records, selectedTab) {
        val now = System.currentTimeMillis()
        val dayMillis = 24 * 60 * 60 * 1000L
        val startTime = when (selectedTab) {
            "Weekly" -> now - (7 * dayMillis)
            "Monthly" -> now - (30 * dayMillis)
            "Yearly" -> now - (365 * dayMillis)
            else -> 0L
        }
        records.filter { it.date >= startTime }.sortedBy { it.date }
    }

    val totalSaved by remember(filteredRecords) {
        derivedStateOf { filteredRecords.sumOf { it.litersSaved.toDouble() }.toFloat() }
    }
    
    val avgRainfall by remember(filteredRecords) {
        derivedStateOf { if (filteredRecords.isNotEmpty()) filteredRecords.map { it.amountMm }.average().toFloat() else 0f }
    }
    
    val tankFillPercentage by remember(tankLevel, userPrefs) {
        derivedStateOf {
            val capacity = userPrefs?.tankCapacityLiters ?: 1f
            if (capacity > 0) (tankLevel / capacity * 100).toInt().coerceIn(0, 100) else 0
        }
    }

    // Pre-calculate chart models to avoid heavy work during composition
    val rainfallChartModel = remember(filteredRecords) {
        if (filteredRecords.isNotEmpty()) {
            entryModelOf(filteredRecords.mapIndexed { index, record -> entryOf(index, record.amountMm) })
        } else null
    }

    val cumulativeChartModel = remember(filteredRecords) {
        if (filteredRecords.isNotEmpty()) {
            var cumulative = 0f
            val cumulativeEntries = filteredRecords.mapIndexed { index, record ->
                cumulative += record.litersSaved
                entryOf(index, cumulative)
            }
            entryModelOf(cumulativeEntries)
        } else null
    }

    val horizontalAxisValueFormatter = remember(filteredRecords) {
        AxisValueFormatter<AxisPosition.Horizontal.Bottom> { value, _ ->
            filteredRecords.getOrNull(value.toInt())?.let {
                SimpleDateFormat("dd/MM", Locale.getDefault()).format(Date(it.date))
            } ?: ""
        }
    }

    PremiumBackground {
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 24.dp),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Header
                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                             Text("📊", fontSize = 24.sp)
                             Spacer(modifier = Modifier.width(12.dp))
                             Column {
                                 Text(
                                    text = "Analytics",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = NeonCyan
                                 )
                                 Text(
                                    text = "Reports & Insights",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextTertiary
                                 )
                             }
                        }
                        Button(
                            onClick = {
                                scope.launch {
                                    snackbarHostState.showSnackbar("Exporting report as PDF...")
                                }
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = GlassWhite),
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier.border(1.dp, GlassBorder, MaterialTheme.shapes.small)
                        ) {
                            Icon(Icons.AutoMirrored.Filled.ExitToApp, null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Export", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }

                // Tab Selector
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .border(1.dp, GlassBorder, MaterialTheme.shapes.medium),
                        color = CardBackground,
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Row {
                            tabs.forEach { tab ->
                                val isSelected = selectedTab == tab
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .clip(MaterialTheme.shapes.medium)
                                        .background(if (isSelected) GlassWhite else Color.Transparent)
                                        .clickable { selectedTab = tab },
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = tab,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = if (isSelected) TextPrimary else TextTertiary,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                }
                            }
                        }
                    }
                }

                // Stats Grid
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            AnalyticsStatCard(
                                label = "TOTAL SAVED",
                                value = "${totalSaved.toInt()} L",
                                trend = if (selectedTab == "Weekly") "↑ 12% vs last week" else "Live Data",
                                trendColor = NeonGreen,
                                modifier = Modifier.weight(1f)
                            )
                            AnalyticsStatCard(
                                label = "AVG RAINFALL",
                                value = String.format(Locale.getDefault(), "%.1f mm", avgRainfall),
                                trend = "From Logs",
                                trendColor = NeonCyan,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            AnalyticsStatCard(
                                label = "TANK FILL",
                                value = "$tankFillPercentage%",
                                trend = "Current Level",
                                trendColor = if (tankFillPercentage > 80) NeonGreen else WarningOrange,
                                modifier = Modifier.weight(1f)
                            )
                            AnalyticsStatCard(
                                label = "EVENTS",
                                value = "${filteredRecords.size}",
                                trend = "Recorded",
                                trendColor = NeonGreen,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Rainfall Chart
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "🌧️ Rainfall (mm) — $selectedTab",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        if (rainfallChartModel != null) {
                            Chart(
                                chart = columnChart(),
                                model = rainfallChartModel,
                                startAxis = rememberStartAxis(),
                                bottomAxis = rememberBottomAxis(valueFormatter = horizontalAxisValueFormatter),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp)
                            )
                        } else {
                            Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                                Text("No records for this period", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            }
                        }
                    }
                }

                // Water Saved Chart
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "💧 Water Saved (L) — Cumulative",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        if (cumulativeChartModel != null) {
                            Chart(
                                chart = lineChart(),
                                model = cumulativeChartModel,
                                startAxis = rememberStartAxis(),
                                bottomAxis = rememberBottomAxis(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(200.dp)
                            )
                        } else {
                            Box(modifier = Modifier.fillMaxWidth().height(200.dp), contentAlignment = Alignment.Center) {
                                Text("No records for this period", style = MaterialTheme.typography.bodyMedium, color = TextSecondary)
                            }
                        }
                    }
                }
                
                // Insights Section
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "💡 Insights",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        val potential = (avgRainfall * (userPrefs?.roofAreaSqm ?: 0f) * 0.85f).toInt()
                        Text(
                            text = "Based on your recent data, you could harvest an average of $potential Litres per rainfall event.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Your total savings of ${totalSaved.toInt()} L is equivalent to ~${(totalSaved/150).toInt()} days of average household use.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun AnalyticsStatCard(label: String, value: String, trend: String, trendColor: Color, modifier: Modifier = Modifier) {
    GlassCard(modifier = modifier) {
        Text(label, style = MaterialTheme.typography.labelMedium)
        Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, color = TextPrimary)
        Spacer(modifier = Modifier.height(4.dp))
        Text(trend, style = MaterialTheme.typography.labelSmall, color = trendColor)
    }
}
