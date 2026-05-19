package com.jalsanchay.tracker.ui.screens

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jalsanchay.tracker.data.RainfallRecordEntity
import com.jalsanchay.tracker.ui.components.*
import com.jalsanchay.tracker.ui.theme.*
import com.jalsanchay.tracker.viewmodel.MainViewModel

@Composable
fun ManualCalculatorScreen(viewModel: MainViewModel) {
    val userPrefs by viewModel.userPreferences.collectAsState(initial = null)
    val records by viewModel.rainfallRecords.collectAsState(initial = emptyList())
    
    var buildingName by remember { mutableStateOf("Residence – Koramangala") }
    var roofArea by remember { mutableStateOf("120") }
    var rainfall by remember { mutableStateOf("18.4") }
    var tankSize by remember { mutableStateOf("2000") }
    var selectedCoeff by remember { mutableStateOf(0.85f) }

    // Initialize from preferences once when they load
    var initialized by remember { mutableStateOf(false) }
    LaunchedEffect(userPrefs) {
        if (!initialized && userPrefs != null) {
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
                initialized = true
            }
        }
    }

    // Safe calculations with derivedStateOf to prevent unnecessary recompositions
    val harvestResult by remember {
        derivedStateOf {
            val areaVal = roofArea.toFloatOrNull() ?: 0f
            val rainVal = rainfall.toFloatOrNull() ?: 0f
            (areaVal * rainVal * selectedCoeff).toInt()
        }
    }

    val fillPercentResult by remember {
        derivedStateOf {
            val tankVal = tankSize.toFloatOrNull() ?: 1f
            if (tankVal > 0) (harvestResult.toFloat() / tankVal).coerceIn(0f, 1f) else 0f
        }
    }

    PremiumBackground {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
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
                        onClick = {
                            buildingName = ""
                            roofArea = ""
                            rainfall = ""
                            tankSize = ""
                            selectedCoeff = 0.85f
                        },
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
                            "$harvestResult",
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
                            "Based on ${roofArea.ifEmpty { "0" }} m² · ${rainfall.ifEmpty { "0" }} mm · $selectedCoeff coefficient",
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
                            Text("${(fillPercentResult * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = NeonGreen)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { fillPercentResult },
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
                            val displayTankSize = tankSize.ifEmpty { "0" }
                            Text("0 L", style = MaterialTheme.typography.labelSmall, fontSize = 8.sp)
                            Text("$harvestResult / $displayTankSize L", style = MaterialTheme.typography.labelSmall, fontSize = 8.sp)
                            Text("$displayTankSize L", style = MaterialTheme.typography.labelSmall, fontSize = 8.sp)
                        }

                        Spacer(modifier = Modifier.height(16.dp))
                        HorizontalDivider(color = GlassBorder.copy(alpha = 0.5f))
                        Spacer(modifier = Modifier.height(16.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text("RUNOFF WATER", style = MaterialTheme.typography.labelSmall, color = TextTertiary)
                                Text("$harvestResult L", style = MaterialTheme.typography.titleSmall, color = NeonGreen)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("COEFFICIENT", style = MaterialTheme.typography.labelSmall, color = TextTertiary)
                                Text("$selectedCoeff", style = MaterialTheme.typography.titleSmall, color = NeonCyan)
                            }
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
                        onClick = { /* Navigate to Tips */ },
                        text = "💡 Tips",
                        modifier = Modifier.weight(1f)
                    )
                    GlassButton(
                        onClick = {
                            val amount = rainfall.toFloatOrNull() ?: 0f
                            val area = roofArea.toFloatOrNull() ?: 0f
                            val capacity = tankSize.toFloatOrNull() ?: 0f
                            if (amount > 0 && area > 0 && capacity > 0) {
                                viewModel.addRainfall(
                                    amountMm = amount,
                                    area = area,
                                    efficiency = selectedCoeff,
                                    capacity = capacity,
                                    surfaceType = when(selectedCoeff) {
                                        0.70f -> "Tile"
                                        0.85f -> "RCC"
                                        0.90f -> "Metal"
                                        0.60f -> "Green"
                                        else -> "RCC"
                                    }
                                )
                            }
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
                }
            }

            if (records.isEmpty()) {
                item {
                    Box(modifier = Modifier.fillMaxWidth().padding(24.dp), contentAlignment = Alignment.Center) {
                        Text("No records found", style = MaterialTheme.typography.bodyMedium, color = TextTertiary)
                    }
                }
            } else {
                items(records.take(10)) { record ->
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                val sdf = remember { java.text.SimpleDateFormat("dd MMM yyyy, HH:mm", java.util.Locale.getDefault()) }
                                Text(sdf.format(java.util.Date(record.date)), style = MaterialTheme.typography.labelSmall, color = TextTertiary)
                                Text("${record.amountMm} mm Rainfall", style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Bold)
                                Text("Roof: ${record.roofAreaSqm.toInt()} m² • Type: ${record.surfaceType}", style = MaterialTheme.typography.labelSmall, color = TextTertiary)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("+${record.litersSaved.toInt()} L", style = MaterialTheme.typography.titleMedium, color = NeonGreen, fontWeight = FontWeight.Bold)
                                Text("Harvested", style = MaterialTheme.typography.labelSmall, color = TextTertiary)
                            }
                        }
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
            visualTransformation = if (isPassword) androidx.compose.ui.text.input.PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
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
