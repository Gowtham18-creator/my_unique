package com.example.myapplication.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.components.*
import com.example.myapplication.ui.theme.*
import com.example.myapplication.viewmodel.MainViewModel

@Composable
fun ManualCalculatorScreen(viewModel: MainViewModel) {
    val userPrefs by viewModel.userPreferences.collectAsState(initial = null)
    var buildingName by remember { mutableStateOf("Residence – Koramangala") }
    var roofArea by remember { mutableStateOf("120") }
    var rainfall by remember { mutableStateOf("18.4") }
    var tankSize by remember { mutableStateOf("2000") }
    var selectedCoeff by remember { mutableStateOf(0.85f) }

    LaunchedEffect(userPrefs) {
        userPrefs?.let {
            roofArea = it.roofAreaSqm.toInt().toString()
            tankSize = it.tankCapacityLiters.toInt().toString()
            selectedCoeff = when(it.surfaceType) {
                "Tile" -> 0.70f
                "RCC" -> 0.85f
                "Metal" -> 0.90f
                "Green" -> 0.60f
                else -> 0.85f
            }
        }
    }

    PremiumBackground {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize(),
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
                         Text("🧮", fontSize = 24.sp)
                         Spacer(modifier = Modifier.width(12.dp))
                         Column {
                             Text(
                                text = "Manual Calculator",
                                style = MaterialTheme.typography.titleLarge,
                                color = NeonCyan
                             )
                             Text(
                                text = "Rainwater Harvesting Estimator",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextTertiary
                             )
                         }
                    }
                    Button(
                        onClick = {},
                        colors = ButtonDefaults.buttonColors(containerColor = GlassWhite),
                        shape = MaterialTheme.shapes.small,
                        modifier = Modifier.border(1.dp, GlassBorder, MaterialTheme.shapes.small)
                    ) {
                        Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("New", style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            // Inputs Section
            item {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    InputLabel(icon = "🏠", label = "Building / Location Name")
                    PremiumTextField(value = buildingName, onValueChange = { buildingName = it })

                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                        Column(modifier = Modifier.weight(1f)) {
                            InputLabel(icon = "📐", label = "Roof Area (m²)")
                            PremiumTextField(value = roofArea, onValueChange = { roofArea = it }, isNumeric = true)
                        }
                        Column(modifier = Modifier.weight(1f)) {
                            InputLabel(icon = "🌧️", label = "Rainfall (mm)")
                            PremiumTextField(value = rainfall, onValueChange = { rainfall = it }, isNumeric = true)
                        }
                    }

                    InputLabel(icon = "🏗️", label = "Runoff Coefficient — Surface Type")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CoeffChip("🧱 Tile\n0.70", 0.70f, selectedCoeff == 0.70f) { selectedCoeff = 0.70f }
                        CoeffChip("🏠 RCC\n0.85", 0.85f, selectedCoeff == 0.85f) { selectedCoeff = 0.85f }
                        CoeffChip("🔩 Metal\n0.90", 0.90f, selectedCoeff == 0.90f) { selectedCoeff = 0.90f }
                        CoeffChip("🌿 Green\n0.60", 0.60f, selectedCoeff == 0.60f) { selectedCoeff = 0.60f }
                    }

                    InputLabel(icon = "🛢️", label = "Tank Size (Litres)")
                    PremiumTextField(value = tankSize, onValueChange = { tankSize = it }, isNumeric = true)
                }
            }

            // Results Section
            item {
                val areaVal = roofArea.toFloatOrNull() ?: 0f
                val rainVal = rainfall.toFloatOrNull() ?: 0f
                val harvest = (areaVal * rainVal * selectedCoeff).toInt()
                val tankVal = tankSize.toFloatOrNull() ?: 1f
                val fillPercent = (harvest / tankVal).coerceIn(0f, 1f)

                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            "ESTIMATED HARVEST",
                            style = MaterialTheme.typography.labelMedium,
                            color = TextTertiary
                        )
                        Text(
                            "$harvest",
                            style = MaterialTheme.typography.headlineLarge.copy(fontSize = 48.sp),
                            color = NeonCyan,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Litres per Rainfall Event",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary
                        )
                        Text(
                            "Based on $roofArea m² · $rainfall mm · $selectedCoeff coefficient",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextTertiary
                        )
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text("Tank Fill", style = MaterialTheme.typography.labelSmall)
                            Text("${(fillPercent * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = NeonGreen)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { fillPercent },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(12.dp)
                                .clip(CircleShape),
                            color = NeonCyan,
                            trackColor = GlassWhite
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("0 L", style = MaterialTheme.typography.labelSmall, fontSize = 8.sp)
                            Text("$harvest / ${tankSize} L", style = MaterialTheme.typography.labelSmall, fontSize = 8.sp)
                            Text("5,000 L", style = MaterialTheme.typography.labelSmall, fontSize = 8.sp)
                        }
                    }
                }
            }

            // Actions
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    GlassButton(
                        onClick = {},
                        text = "💡 Tips",
                        modifier = Modifier.weight(1f)
                    )
                    GlassButton(
                        onClick = {
                            val amount = rainfall.toFloatOrNull() ?: 0f
                            val area = roofArea.toFloatOrNull() ?: 0f
                            val capacity = tankSize.toFloatOrNull() ?: 0f
                            viewModel.addRainfall(amount, area, selectedCoeff, capacity)
                        },
                        text = "💾 Save",
                        modifier = Modifier.weight(1.5f),
                        containerColor = NeonCyan.copy(alpha = 0.2f)
                    )
                }
            }
            
            // Saved Records Title
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("📋", fontSize = 18.sp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            "Saved Records",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    TextButton(onClick = {}) {
                        Text("View All", color = NeonCyan)
                    }
                }
            }
        }
    }
}

@Composable
fun InputLabel(icon: String, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 8.dp)) {
        Text(icon, fontSize = 14.sp)
        Spacer(modifier = Modifier.width(8.dp))
        Text(label, style = MaterialTheme.typography.labelLarge, color = TextSecondary)
    }
}

@Composable
fun PremiumTextField(
    value: String,
    onValueChange: (String) -> Unit,
    isNumeric: Boolean = false,
    isPassword: Boolean = false
) {
    Surface(
        color = CardBackground,
        shape = MaterialTheme.shapes.medium,
        modifier = Modifier
            .fillMaxWidth()
            .border(1.dp, GlassBorder, MaterialTheme.shapes.medium)
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.padding(16.dp),
            textStyle = MaterialTheme.typography.titleMedium.copy(
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            ),
            keyboardOptions = KeyboardOptions(
                keyboardType = if (isPassword) KeyboardType.Password
                else if (isNumeric) KeyboardType.Number
                else KeyboardType.Text
            ),
            visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
            cursorBrush = SolidColor(NeonCyan)
        )
    }
}

@Composable
fun RowScope.CoeffChip(label: String, coeff: Float, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .weight(1f)
            .height(64.dp)
            .border(
                1.dp,
                if (selected) NeonCyan else GlassBorder,
                MaterialTheme.shapes.medium
            ),
        color = if (selected) NeonCyan.copy(alpha = 0.1f) else CardBackground,
        shape = MaterialTheme.shapes.medium
    ) {
        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(4.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                color = if (selected) TextPrimary else TextSecondary,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                lineHeight = 14.sp
            )
        }
    }
}
