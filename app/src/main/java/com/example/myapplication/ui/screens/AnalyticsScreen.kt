package com.example.myapplication.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.components.*
import com.example.myapplication.ui.theme.*
import com.example.myapplication.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@Composable
fun AnalyticsScreen(viewModel: MainViewModel) {
    var selectedTab by remember { mutableStateOf("Weekly") }
    val tabs = listOf("Weekly", "Monthly", "Yearly")
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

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
                            Icon(Icons.Default.ExitToApp, null, modifier = Modifier.size(16.dp))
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
                                value = "12,450 L",
                                trend = "↑ 18% vs last week",
                                trendColor = NeonGreen,
                                modifier = Modifier.weight(1f)
                            )
                            AnalyticsStatCard(
                                label = "AVG RAINFALL",
                                value = "14.2 mm",
                                trend = "↑ 6% vs avg",
                                trendColor = NeonCyan,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            AnalyticsStatCard(
                                label = "TANK AVG FILL",
                                value = "68%",
                                trend = "↓ 4% vs last week",
                                trendColor = WarningOrange,
                                modifier = Modifier.weight(1f)
                            )
                            AnalyticsStatCard(
                                label = "HARVEST EVENTS",
                                value = "7",
                                trend = "↑ 2 more events",
                                trendColor = NeonGreen,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Daily Rainfall Chart Placeholder
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "🌧️ Daily Rainfall (mm) — This Week",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp)
                                .background(GlassWhite.copy(alpha = 0.05f), MaterialTheme.shapes.medium),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            Row(
                                modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp),
                                horizontalArrangement = Arrangement.SpaceEvenly,
                                verticalAlignment = Alignment.Bottom
                            ) {
                                listOf(0.4f, 0.7f, 0.5f, 0.9f, 0.3f, 0.6f, 0.8f).forEach { h ->
                                    Box(
                                        modifier = Modifier
                                            .width(20.dp)
                                            .fillMaxHeight(h)
                                            .background(ElectricBlue.copy(alpha = 0.3f), MaterialTheme.shapes.extraSmall)
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Today").forEach { day ->
                                Text(
                                    day,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (day == "Today") NeonCyan else TextTertiary,
                                    fontSize = 8.sp
                                )
                            }
                        }
                    }
                }

                // Cumulative Water Saved Chart Placeholder
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "💧 Cumulative Water Saved (L) — This Week",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(24.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(150.dp),
                            contentAlignment = Alignment.Center
                        ) {
                             Canvas(modifier = Modifier.fillMaxSize()) {
                                 val points = listOf(0.1f, 0.2f, 0.25f, 0.4f, 0.55f, 0.7f, 0.9f)
                                 val path = Path().apply {
                                     moveTo(0f, size.height * (1 - points[0]))
                                     points.forEachIndexed { index, p ->
                                         lineTo(index * size.width / 6f, size.height * (1 - p))
                                     }
                                 }
                                 drawPath(
                                     path = path,
                                     brush = Brush.horizontalGradient(listOf(NeonCyan, ElectricBlue)),
                                     style = Stroke(width = 3.dp.toPx())
                                 )
                             }
                        }
                    }
                }
                
                // Tank Usage Breakdown
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            "📊 Tank Usage Breakdown",
                            style = MaterialTheme.typography.titleSmall,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(modifier = Modifier.size(40.dp).background(NeonCyan, CircleShape))
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Household Use", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                            Text("60%", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                        }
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
