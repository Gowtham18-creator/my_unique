package com.jalsanchay.tracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.jalsanchay.tracker.ui.screens.*
import com.jalsanchay.tracker.ui.theme.*
import com.jalsanchay.tracker.viewmodel.MainViewModel

class MainActivity : ComponentActivity() {
    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            JalSanchayTheme {
                MainApp(viewModel)
            }
        }
    }
}

sealed class Screen(val route: String, val label: String, val icon: ImageVector, val emoji: String) {
    object Home : Screen("home", "Home", Icons.Default.Home, "🏠")
    object Calculate : Screen("calculate", "Calculate", Icons.Default.Build, "🧮")
    object Knowledge : Screen("knowledge", "Knowledge", Icons.Default.Info, "📚")
    object Analytics : Screen("analytics", "Analytics", Icons.Default.Share, "📊")
    object Profile : Screen("profile", "Profile", Icons.Default.Person, "👤")
    object Login : Screen("login", "Login", Icons.Default.Lock, "🔐")
}

val navItems = listOf(
    Screen.Home,
    Screen.Calculate,
    Screen.Knowledge,
    Screen.Analytics
)

@Composable
fun MainApp(viewModel: MainViewModel) {
    val navController = rememberNavController()
    val currentUser by viewModel.currentUser.collectAsState()
    
    // Determine start destination
    val startDestination = if (currentUser != null) Screen.Home.route else Screen.Login.route

    Scaffold(
        bottomBar = {
            if (currentUser != null) {
                Surface(
                    color = CardBackground,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(80.dp),
                    tonalElevation = 8.dp
                ) {
                    Row(
                        modifier = Modifier.fillMaxSize(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val navBackStackEntry by navController.currentBackStackEntryAsState()
                        val currentDestination = navBackStackEntry?.destination
                        
                        navItems.forEach { screen ->
                            val selected = currentDestination?.hierarchy?.any { it.route == screen.route } == true
                            
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier
                                    .weight(1f)
                                    .clickable {
                                        navController.navigate(screen.route) {
                                            popUpTo(navController.graph.findStartDestination().id) {
                                                saveState = true
                                            }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                            ) {
                                 Surface(
                                    color = if (selected) NeonCyan.copy(alpha = 0.15f) else Color.Transparent,
                                    shape = MaterialTheme.shapes.medium,
                                    modifier = Modifier.padding(bottom = 4.dp)
                                 ) {
                                     Box(modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)) {
                                         Text(screen.emoji, fontSize = 20.sp)
                                     }
                                 }
                                 Text(
                                    text = screen.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (selected) NeonCyan else TextTertiary,
                                    fontSize = 10.sp
                                 )
                                 if (selected) {
                                     Box(
                                        modifier = Modifier
                                            .padding(top = 4.dp)
                                            .size(4.dp)
                                            .background(NeonCyan, CircleShape)
                                     )
                                 }
                            }
                        }
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = startDestination,
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            composable(Screen.Login.route) {
                LoginScreen(viewModel, onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                })
            }
            composable(Screen.Home.route) { 
                DashboardScreen(
                    viewModel = viewModel,
                    onNavigateToCalculate = {
                        navController.navigate(Screen.Calculate.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    },
                    onNavigateToProfile = {
                        navController.navigate(Screen.Profile.route)
                    }
                ) 
            }
            composable(Screen.Calculate.route) { ManualCalculatorScreen(viewModel) }
            composable(Screen.Knowledge.route) { KnowledgeScreen() }
            composable(Screen.Analytics.route) { AnalyticsScreen(viewModel) }
            composable(Screen.Profile.route) { 
                ProfileScreen(
                    viewModel = viewModel,
                    onLogout = {
                        navController.navigate(Screen.Login.route) {
                            popUpTo(0) { inclusive = true }
                        }
                    },
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }
        }
    }
}
