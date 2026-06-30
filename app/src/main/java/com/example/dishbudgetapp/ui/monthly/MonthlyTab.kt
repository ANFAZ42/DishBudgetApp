package com.example.dishbudgetapp.ui.monthly

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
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
import com.example.dishbudgetapp.ui.components.DateUtils
import com.example.dishbudgetapp.ui.components.DayDetailsDialog
import com.example.dishbudgetapp.ui.components.GlassCard
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun MonthlyTab(
    repository: DataRepository,
    modifier: Modifier = Modifier
) {
    val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val monthTitleFormat = SimpleDateFormat("MMMM yyyy", Locale.getDefault())
    var selectedDateStr by remember { mutableStateOf(dateFormat.format(Date())) }

    val (startDateStr, endDateStr, monthTitle) = remember(selectedDateStr) {
        val cal = Calendar.getInstance()
        try {
            val d = dateFormat.parse(selectedDateStr)
            if (d != null) cal.time = d
        } catch (_: Exception) {}

        // Go to start of month
        cal.set(Calendar.DAY_OF_MONTH, 1)
        val start = dateFormat.format(cal.time)

        // Title
        val title = monthTitleFormat.format(cal.time)

        // Go to end of month
        cal.set(Calendar.DAY_OF_MONTH, cal.getActualMaximum(Calendar.DAY_OF_MONTH))
        val end = dateFormat.format(cal.time)

        Triple(start, end, title)
    }

    val monthlyEntries by repository.getEntriesInDateRange(startDateStr, endDateStr).collectAsState(initial = emptyList())

    val monthlyTotal = monthlyEntries.sumOf { it.totalCost }
    var detailDate by remember { mutableStateOf<String?>(null) }

    if (detailDate != null) {
        DayDetailsDialog(
            date = detailDate!!,
            repository = repository,
            onDismiss = { detailDate = null }
        )
    }

    val categoryBreakdown = remember(monthlyEntries) {
        monthlyEntries.groupBy { it.category }
            .mapValues { it.value.sumOf { entry -> entry.totalCost } }
            .toList()
            .sortedByDescending { it.second }
    }

    val dailyTotals = remember(monthlyEntries, startDateStr, endDateStr) {
        val totals = mutableListOf<Pair<String, Double>>()
        val cal = Calendar.getInstance()
        try {
            val start = dateFormat.parse(startDateStr)
            if (start != null) {
                cal.time = start
                val month = cal.get(Calendar.MONTH)
                while (cal.get(Calendar.MONTH) == month) {
                    val dateStr = dateFormat.format(cal.time)
                    val total = monthlyEntries.filter { it.date == dateStr }.sumOf { it.totalCost }
                    if (total > 0) {
                        totals.add(dateStr to total)
                    }
                    cal.add(Calendar.DAY_OF_MONTH, 1)
                }
            }
        } catch (_: Exception) {}
        totals.reversed()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Select Month:", fontWeight = FontWeight.Bold)
            CustomDatePickerButton(selectedDate = selectedDateStr, onDateSelected = { selectedDateStr = it })
        }

        Text(
            text = monthTitle,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        // Monthly total card
        GlassCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Monthly Total:", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("₹${String.format("%.2f", monthlyTotal)}", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = MaterialTheme.colorScheme.primary)
            }
        }

        Text("Category Breakdown:", fontWeight = FontWeight.Bold, fontSize = 16.sp)

        if (categoryBreakdown.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text("No entries recorded for this month.", color = Color.Gray)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(categoryBreakdown) { (category, total) ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(category, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                            
                            val percentage = if (monthlyTotal > 0) (total / monthlyTotal) * 100 else 0.0
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "${String.format("%.1f", percentage)}%",
                                    fontSize = 13.sp,
                                    color = Color.Gray
                                )
                                Text(
                                    "₹${String.format("%.2f", total)}",
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }

                if (dailyTotals.isNotEmpty()) {
                    item {
                        Text(
                            "Daily Activity:",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
                        )
                    }

                    items(dailyTotals) { (dateStr, total) ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { detailDate = dateStr },
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.3f))
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(DateUtils.formatDisplayDate(dateStr), fontWeight = FontWeight.Medium)
                                Text(
                                    "₹${String.format("%.2f", total)}",
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
