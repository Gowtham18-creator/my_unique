package com.example.myapplication.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.components.*
import com.example.myapplication.ui.theme.*

data class Article(
    val title: String,
    val description: String,
    val tag: String,
    val icon: String
)

val articles = listOf(
    Article(
        "How Rooftop Rainwater Harvesting Works",
        "Rooftop RWH captures rain from your roof and routes it through filters into a storage tank. The key components include a catchment area, downpipe, first-flush diverter, filter, and storage tank.",
        "BASICS",
        "🏠"
    ),
    Article(
        "Recharge Your Local Aquifer",
        "Instead of running off, rainwater can be directed into recharge pits, percolation tanks, or injection wells to replenish quality significantly.",
        "GROUNDWATER",
        "🌍"
    )
)

@Composable
fun KnowledgeScreen() {
    PremiumBackground {
        LazyColumn(
            modifier = Modifier
                .fillMaxSize(),
            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            // Header
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                     Text("📚", fontSize = 24.sp)
                     Spacer(modifier = Modifier.width(12.dp))
                     Column {
                         Text(
                            text = "Knowledge & Tips",
                            style = MaterialTheme.typography.titleLarge,
                            color = NeonCyan
                         )
                         Text(
                            text = "Learn • Conserve • Recharge",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextTertiary
                         )
                     }
                }
            }

            // Daily Tip Banner
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.large)
                        .border(1.dp, GlassBorder, MaterialTheme.shapes.large),
                    color = NeonCyan.copy(alpha = 0.1f)
                ) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        NeonBadge(text = "Daily Tip", color = NeonCyan)
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            "Harvest every drop of rain that falls on your roof — even 10mm can save 1,000+ litres!",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            "A first-flush diverter removes the first dirty water, improving quality significantly.",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            // Section Title
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("📖", fontSize = 18.sp)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        "Guides & Articles",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            // Articles List
            items(articles) { article ->
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(120.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(article.icon, fontSize = 64.sp)
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            NeonBadge(text = article.tag, color = ElectricBlue)
                            Icon(Icons.Default.KeyboardArrowRight, null, tint = TextTertiary)
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = article.title,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = article.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }
        }
    }
}
