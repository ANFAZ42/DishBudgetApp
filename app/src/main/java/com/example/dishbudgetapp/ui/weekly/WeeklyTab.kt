package com.example.dishbudgetapp.ui.weekly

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
import com.example.dishbudgetapp.data.Entry
import com.example.dishbudgetapp.ui.components.CustomDatePickerButton
import com.example.dishbudgetapp.ui.components.DateUtils
import com.example.dishbudgetapp.ui.components.DayDetailsDialog
import com.example.dishbudgetapp.ui.components.GlassCard
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun WeeklyTab(
    repository: DataRepository,
    modifier: Modifier = Modifier
) {
    val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val displayFormat = SimpleDateFormat("EEEE, MMM dd", Locale.getDefault())
    var anchorDate by remember { mutableStateOf(dateFormat.format(Date())) }

    // Calculate Monday to Sunday dates
    val (mondayStr, sundayStr, daysOfWeek) = remember(anchorDate) {
        val cal = Calendar.getInstance()
        // Parse anchor date
        try {
            val d = dateFormat.parse(anchorDate)
            if (d != null) cal.time = d
        } catch (_: Exception) {}

        // Go to Monday
        cal.firstDayOfWeek = Calendar.MONDAY
        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        
        val monday = dateFormat.format(cal.time)
        val days = mutableListOf<Pair<String, String>>() // Pair of Date String and Display name (e.g. "2026-06-30" to "Monday, Jun 30")
        
        for (i in 0..6) {
            days.add(Pair(dateFormat.format(cal.time), displayFormat.format(cal.time)))
            cal.add(Calendar.DAY_OF_MONTH, 1)
        }
        
        cal.add(Calendar.DAY_OF_MONTH, -1) // Reset back to Sunday
        val sunday = dateFormat.format(cal.time)

        Triple(monday, sunday, days)
    }

    val weeklyEntries by repository.getEntriesInDateRange(mondayStr, sundayStr).collectAsState(initial = emptyList())

    // Group entries by date
    val dayTotals = remember(weeklyEntries, daysOfWeek) {
        daysOfWeek.map { (dateStr, _) ->
            val dayEntries = weeklyEntries.filter { it.date == dateStr }
            val total = dayEntries.sumOf { it.totalCost }
            val displayStr = DateUtils.formatDisplayDate(dateStr)
            Triple(dateStr, displayStr, total)
        }
    }

    val weeklyTotal = dayTotals.sumOf { it.third }
    var detailDate by remember { mutableStateOf<String?>(null) }

    if (detailDate != null) {
        DayDetailsDialog(
            date = detailDate!!,
            repository = repository,
            onDismiss = { detailDate = null }
        )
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
            Text("Week of:", fontWeight = FontWeight.Bold)
            CustomDatePickerButton(selectedDate = anchorDate, onDateSelected = { anchorDate = it })
        }

        Text(
            text = "Range: ${DateUtils.formatDisplayDate(mondayStr)} to ${DateUtils.formatDisplayDate(sundayStr)}",
            fontSize = 14.sp,
            color = MaterialTheme.colorScheme.secondary,
            fontWeight = FontWeight.SemiBold
        )

        // Weekly Total Card
        GlassCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Weekly Total Cost:", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("₹${String.format("%.2f", weeklyTotal)}", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = MaterialTheme.colorScheme.primary)
            }
        }

        // Daily breakdown
        Text("Daily Breakdown:", fontWeight = FontWeight.Bold, fontSize = 16.sp)

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(dayTotals) { (dateStr, displayStr, total) ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { detailDate = dateStr },
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(displayStr, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                            Text(dateStr, fontSize = 12.sp, color = Color.Gray)
                        }
                        
                        Text(
                            "₹${String.format("%.2f", total)}",
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = if (total > 0) MaterialTheme.colorScheme.primary else Color.Gray
                        )
                    }
                }
            }
        }
    }
}
