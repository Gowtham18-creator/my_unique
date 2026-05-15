package com.example.myapplication.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.components.*
import com.example.myapplication.ui.theme.*
import com.example.myapplication.viewmodel.MainViewModel

@Composable
fun LoginScreen(
    viewModel: MainViewModel,
    onLoginSuccess: () -> Unit
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isRegistering by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    PremiumBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Surface(
                modifier = Modifier.size(80.dp),
                shape = MaterialTheme.shapes.medium,
                color = NeonCyan.copy(alpha = 0.2f)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text("💧", fontSize = 40.sp)
                }
            }
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(
                text = if (isRegistering) "Create Account" else "Welcome Back",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary
            )
            
            Text(
                text = if (isRegistering) "Start your water saving journey" else "Sign in to continue tracking",
                style = MaterialTheme.typography.bodyMedium,
                color = TextTertiary
            )
            
            Spacer(modifier = Modifier.height(40.dp))
            
            GlassCard(modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Text("Email Address", style = MaterialTheme.typography.labelMedium)
                    PremiumTextField(
                        value = email,
                        onValueChange = { email = it; errorMessage = null },
                        isNumeric = false
                    )
                    
                    Text("Password", style = MaterialTheme.typography.labelMedium)
                    PremiumTextField(
                        value = password,
                        onValueChange = { password = it; errorMessage = null },
                        isNumeric = false,
                        isPassword = true
                    )
                }
            }
            
            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(text = errorMessage!!, color = Color.Red, style = MaterialTheme.typography.bodySmall)
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            GlassButton(
                onClick = {
                    if (isRegistering) {
                        viewModel.register(email, password, { onLoginSuccess() }, { errorMessage = it })
                    } else {
                        viewModel.login(email, password, { onLoginSuccess() }, { errorMessage = it })
                    }
                },
                text = if (isRegistering) "Register" else "Login",
                modifier = Modifier.fillMaxWidth(),
                containerColor = NeonCyan.copy(alpha = 0.2f)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            TextButton(onClick = { isRegistering = !isRegistering }) {
                Text(
                    text = if (isRegistering) "Already have an account? Login" else "Don't have an account? Register",
                    color = NeonCyan
                )
            }
        }
    }
}
