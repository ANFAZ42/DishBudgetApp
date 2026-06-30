package com.example.dishbudgetapp.ui.range

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dishbudgetapp.data.DataRepository
import com.example.dishbudgetapp.ui.components.CustomDatePickerButton
import com.example.dishbudgetapp.ui.components.GlassCard
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@Composable
fun RangeTab(
    repository: DataRepository,
    modifier: Modifier = Modifier
) {
    val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    
    // Default range is 7 days ago to today
    var startDateStr by remember {
        val date = Date(System.currentTimeMillis() - 7 * 24 * 60 * 60 * 1000)
        mutableStateOf(dateFormat.format(date))
    }
    var endDateStr by remember { mutableStateOf(dateFormat.format(Date())) }

    val rangeEntries by repository.getEntriesInDateRange(startDateStr, endDateStr).collectAsState(initial = emptyList())
    val rangeTotal = rangeEntries.sumOf { it.totalCost }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Date selectors row
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("From:", fontWeight = FontWeight.Bold)
                CustomDatePickerButton(selectedDate = startDateStr, onDateSelected = { startDateStr = it })
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("To:", fontWeight = FontWeight.Bold)
                CustomDatePickerButton(selectedDate = endDateStr, onDateSelected = { endDateStr = it })
            }
        }

        // Total display
        GlassCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Total in Range:", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("$${String.format("%.2f", rangeTotal)}", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = MaterialTheme.colorScheme.primary)
            }
        }

        Text("Entries:", fontWeight = FontWeight.Bold, fontSize = 16.sp)

        if (rangeEntries.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text("No entries in this date range.", color = Color.Gray)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(rangeEntries) { entry ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(entry.dish, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                                Text("${entry.date} • ${entry.category}", fontSize = 12.sp, color = Color.Gray)
                                Text("${entry.quantity} x $${String.format("%.2f", entry.rate)}", fontSize = 13.sp)
                            }
                            
                            Text(
                                "$${String.format("%.2f", entry.totalCost)}",
                                fontWeight = FontWeight.Bold,
                                fontSize = 16.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
            }
        }
    }
}
