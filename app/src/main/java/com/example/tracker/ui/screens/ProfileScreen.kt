package com.jalsanchay.tracker.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.jalsanchay.tracker.ui.components.*
import com.jalsanchay.tracker.ui.theme.*
import com.jalsanchay.tracker.viewmodel.MainViewModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    viewModel: MainViewModel,
    onLogout: () -> Unit,
    onBack: () -> Unit
) {
    val userPrefs by viewModel.userPreferences.collectAsState(initial = null)
    var userName by remember { mutableStateOf("") }
    var roofArea by remember { mutableStateOf("") }
    var tankCapacity by remember { mutableStateOf("") }
    var surfaceType by remember { mutableStateOf("RCC") }
    var showLogoutDialog by remember { mutableStateOf(false) }
    
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Update local state when preferences load
    LaunchedEffect(userPrefs) {
        userPrefs?.let {
            userName = it.userName
            roofArea = it.roofAreaSqm.toInt().toString()
            tankCapacity = it.tankCapacityLiters.toInt().toString()
            surfaceType = it.surfaceType
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = CardBackground,
            title = { Text("Logout", color = TextPrimary) },
            text = { Text("Are you sure you want to log out?", color = TextSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    showLogoutDialog = false
                    viewModel.logout()
                    onLogout()
                }) {
                    Text("Logout", color = Color.Red)
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Cancel", color = TextPrimary)
                }
            }
        )
    }

    PremiumBackground {
        Scaffold(
            containerColor = Color.Transparent,
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text("Profile & Settings", style = MaterialTheme.typography.titleLarge, color = NeonCyan) },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = NeonCyan)
                        }
                    },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = Color.Transparent
                    )
                )
            },
            snackbarHost = { SnackbarHost(snackbarHostState) }
        ) { padding ->
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding),
                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 8.dp, bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                // Profile Section
                item {
                    GlassCard(modifier = Modifier.fillMaxWidth()) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                            Surface(
                                modifier = Modifier.size(80.dp),
                                shape = CircleShape,
                                color = NeonCyan.copy(alpha = 0.1f),
                                border = BorderStroke(1.dp, NeonCyan)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text("👤", fontSize = 40.sp)
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                            Text("User Profile", style = MaterialTheme.typography.labelMedium)
                            Spacer(modifier = Modifier.height(8.dp))
                            PremiumTextField(
                                value = userName,
                                onValueChange = { userName = it },
                                isNumeric = false
                            )
                        }
                    }
                }

                // Default Home Setup Section
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Text(
                            "Default Home Setup",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        
                        GlassCard(modifier = Modifier.fillMaxWidth()) {
                            Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                                Column {
                                    Text("Roof Area (m²)", style = MaterialTheme.typography.labelMedium)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    PremiumTextField(
                                        value = roofArea,
                                        onValueChange = { roofArea = it },
                                        isNumeric = true
                                    )
                                }
                                
                                Column {
                                    Text("Tank Capacity (Litres)", style = MaterialTheme.typography.labelMedium)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    PremiumTextField(
                                        value = tankCapacity,
                                        onValueChange = { tankCapacity = it },
                                        isNumeric = true
                                    )
                                }
                                
                                Column {
                                    Text("Surface Type", style = MaterialTheme.typography.labelMedium)
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        SurfaceChip("Tile", surfaceType == "Tile") { surfaceType = "Tile" }
                                        SurfaceChip("RCC", surfaceType == "RCC") { surfaceType = "RCC" }
                                        SurfaceChip("Metal", surfaceType == "Metal") { surfaceType = "Metal" }
                                        SurfaceChip("Green", surfaceType == "Green") { surfaceType = "Green" }
                                    }
                                }
                            }
                        }
                    }
                }

                // Save Button
                item {
                    GlassButton(
                        onClick = {
                            viewModel.saveUserPreferences(
                                name = userName,
                                area = roofArea.toFloatOrNull() ?: 0f,
                                capacity = tankCapacity.toFloatOrNull() ?: 0f,
                                type = surfaceType
                            )
                            scope.launch {
                                snackbarHostState.showSnackbar("Profile Updated Successfully")
                            }
                        },
                        text = "Save Changes",
                        modifier = Modifier.fillMaxWidth(),
                        containerColor = NeonGreen.copy(alpha = 0.2f)
                    )
                }

                // Logout Section
                item {
                    Button(
                        onClick = { showLogoutDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(56.dp)
                            .border(1.dp, Color.Red.copy(alpha = 0.3f), MaterialTheme.shapes.medium),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent,
                            contentColor = Color.Red
                        ),
                        shape = MaterialTheme.shapes.medium
                    ) {
                        Icon(Icons.Default.ExitToApp, null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Logout Session", style = MaterialTheme.typography.titleMedium)
                    }
                }
            }
        }
    }
}

@Composable
fun RowScope.SurfaceChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = Modifier
            .weight(1f)
            .height(48.dp)
            .border(
                1.dp,
                if (selected) NeonCyan else GlassBorder,
                MaterialTheme.shapes.small
            ),
        color = if (selected) NeonCyan.copy(alpha = 0.1f) else Color.Transparent,
        shape = MaterialTheme.shapes.small
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (selected) TextPrimary else TextTertiary
            )
        }
    }
}
