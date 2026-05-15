package com.example.myapplication.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.*
import kotlin.math.sin

@Composable
fun WaterTank(
    percentage: Float,
    currentLiters: Float,
    capacityLiters: Float,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "wave")
    val waveOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 2 * Math.PI.toFloat(),
        animationSpec = infiniteRepeatable(
            animation = tween(2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "waveOffset"
    )

    val animatedPercentage by animateFloatAsState(
        targetValue = percentage.coerceIn(0f, 1f),
        animationSpec = tween(durationMillis = 1500),
        label = "tankLevel"
    )

    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(width = 280.dp, height = 180.dp)
                .padding(8.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 2.dp.toPx()
                val cornerRadius = 24.dp.toPx()
                
                // Tank Outline
                drawRoundRect(
                    color = GlassBorder,
                    size = size,
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(cornerRadius),
                    style = Stroke(width = strokeWidth)
                )

                val tankPath = Path().apply {
                    addRoundRect(
                        androidx.compose.ui.geometry.RoundRect(
                            rect = androidx.compose.ui.geometry.Rect(Offset.Zero, size),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(cornerRadius)
                        )
                    )
                }

                clipPath(tankPath) {
                    val waterHeight = size.height * animatedPercentage
                    val waterTop = size.height - waterHeight

                    val wavePath = Path().apply {
                        moveTo(0f, waterTop)
                        val waveAmplitude = 10.dp.toPx()
                        val waveLength = size.width
                        
                        for (x in 0..size.width.toInt()) {
                            val y = waterTop + waveAmplitude * sin(x.toFloat() / waveLength * 2 * Math.PI.toFloat() + waveOffset)
                            lineTo(x.toFloat(), y)
                        }
                        
                        lineTo(size.width, size.height)
                        lineTo(0f, size.height)
                        close()
                    }

                    drawPath(
                        path = wavePath,
                        brush = Brush.verticalGradient(
                            colors = listOf(NeonCyan, ElectricBlue),
                            startY = waterTop - 20.dp.toPx(),
                            endY = size.height
                        ),
                        alpha = 0.8f
                    )
                    
                    val wavePath2 = Path().apply {
                        moveTo(0f, waterTop + 5.dp.toPx())
                        val waveAmplitude = 8.dp.toPx()
                        val waveLength = size.width
                        
                        for (x in 0..size.width.toInt()) {
                            val y = waterTop + 5.dp.toPx() + waveAmplitude * sin(x.toFloat() / waveLength * 2 * Math.PI.toFloat() - waveOffset + 1f)
                            lineTo(x.toFloat(), y)
                        }
                        
                        lineTo(size.width, size.height)
                        lineTo(0f, size.height)
                        close()
                    }
                    
                    drawPath(
                        path = wavePath2,
                        color = Color.White.copy(alpha = 0.1f)
                    )
                }
            }
            
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "${currentLiters.toInt()} L",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                )
                Text(
                    text = "of ${capacityLiters.toInt()} L",
                    style = MaterialTheme.typography.labelMedium,
                    color = TextSecondary
                )
            }
        }
        
        Spacer(modifier = Modifier.height(16.dp))
        
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
             Text(
                text = "${(animatedPercentage * 100).toInt()}%",
                style = MaterialTheme.typography.titleLarge,
                color = NeonCyan,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = "Filling",
                style = MaterialTheme.typography.bodySmall,
                color = TextTertiary
            )
        }
    }
}
