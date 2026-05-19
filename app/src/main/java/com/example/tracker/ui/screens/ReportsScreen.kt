package com.jalsanchay.tracker.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.jalsanchay.tracker.data.RainfallRecordEntity
import com.jalsanchay.tracker.viewmodel.MainViewModel
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ReportsScreen(viewModel: MainViewModel) {
    val rainfallRecords by viewModel.rainfallRecords.collectAsState(initial = emptyList())
    val dateFormat = remember { SimpleDateFormat("dd MMM yyyy", Locale.getDefault()) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            Text(
                text = "Savings Report",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.height(16.dp))
        }

        if (rainfallRecords.isEmpty()) {
            item {
                Box(modifier = Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No records yet. Start adding rainfall data!")
                }
            }
        } else {
            item {
                Text(
                    text = "Recent History",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            items(rainfallRecords) { record ->
                Card(
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .padding(16.dp)
                            .fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            val dateText = remember(record.date) { dateFormat.format(Date(record.date)) }
                            Text(text = dateText, style = MaterialTheme.typography.labelLarge)
                            Text(text = "${record.amountMm} mm rainfall", style = MaterialTheme.typography.bodySmall)
                        }
                        Text(
                            text = "+${record.litersSaved.toInt()} L",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }
            
            item {
                Spacer(modifier = Modifier.height(24.dp))
                SimpleChart(rainfallRecords)
            }
        }
    }
}

@Composable
fun SimpleChart(records: List<RainfallRecordEntity>) {
    val recentRecords = remember(records) { records.take(7).reversed() }
    val maxLiters = remember(recentRecords) { recentRecords.maxOfOrNull { it.litersSaved } ?: 1f }

    Column {
        Text(text = "Last 7 Entries", style = MaterialTheme.typography.titleSmall)
        Spacer(modifier = Modifier.height(16.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(200.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            recentRecords.forEach { record ->
                val barHeight = remember(record.litersSaved, maxLiters) {
                    if (maxLiters > 0) (record.litersSaved / maxLiters) * 180 else 0f
                }
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(barHeight.dp)
                        .background(MaterialTheme.colorScheme.secondary, MaterialTheme.shapes.small)
                )
            }
        }
    }
}
