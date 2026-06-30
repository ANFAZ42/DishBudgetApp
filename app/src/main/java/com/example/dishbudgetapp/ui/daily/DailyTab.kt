package com.example.dishbudgetapp.ui.daily

import android.app.DatePickerDialog
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dishbudgetapp.data.DataRepository
import com.example.dishbudgetapp.data.Entry
import com.example.dishbudgetapp.export.CsvExporter
import com.example.dishbudgetapp.export.PdfExporter
import com.example.dishbudgetapp.ui.components.CustomDatePickerButton
import com.example.dishbudgetapp.ui.components.GlassCard
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun DailyTab(
    repository: DataRepository,
    onEditEntry: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    val context = LocalContext.current
    
    val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    var selectedDate by remember { mutableStateOf(dateFormat.format(Date())) }

    val entries by repository.getEntriesForDate(selectedDate).collectAsState(initial = emptyList())
    val categories by repository.allCategories.collectAsState(initial = emptyList())
    val allEntries by repository.allEntries.collectAsState(initial = emptyList())

    // Calculations
    val grandTotal = entries.sumOf { it.totalCost }
    
    // Sort grouped entries by category order
    val groupedEntries = remember(entries, categories) {
        val categoryOrder = categories.map { it.name }
        entries.groupBy { it.category }
            .toList()
            .sortedBy { (category, _) -> 
                val index = categoryOrder.indexOf(category)
                if (index == -1) Int.MAX_VALUE else index
            }
            .toMap()
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Date Selector & Duplicate row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            CustomDatePickerButton(selectedDate = selectedDate, onDateSelected = { selectedDate = it })

            Button(
                onClick = {
                    // Open date picker for target duplicate date
                    val calendar = Calendar.getInstance()
                    val datePickerDialog = DatePickerDialog(
                        context,
                        { _, year, month, dayOfMonth ->
                            val targetDate = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth)
                            coroutineScope.launch {
                                repository.duplicateDay(selectedDate, targetDate)
                                ScaffoldMessenger.showSnackbar(coroutineScope, "Day duplicated successfully!")
                            }
                        },
                        calendar.get(Calendar.YEAR),
                        calendar.get(Calendar.MONTH),
                        calendar.get(Calendar.DAY_OF_MONTH)
                    )
                    datePickerDialog.setTitle("Duplicate to Date")
                    datePickerDialog.show()
                },
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary)
            ) {
                Text("Duplicate")
            }
        }

        // Export Row
        if (entries.isNotEmpty()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { CsvExporter.exportToCsv(context, allEntries) },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("Export All CSV")
                }
                
                OutlinedButton(
                    onClick = { PdfExporter.exportToPdf(context, entries) },
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Share, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("Export Day PDF")
                }
            }
        }

        // Summary Card
        GlassCard {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Daily Total Spend:", fontWeight = FontWeight.Bold, fontSize = 18.sp)
                Text("₹${String.format("%.2f", grandTotal)}", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = MaterialTheme.colorScheme.primary)
            }
        }

        // Entries List
        if (entries.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentAlignment = Alignment.Center
            ) {
                Text("No entries for this day. Tap + to add!", color = Color.Gray)
            }
        } else {
            LazyColumn(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                groupedEntries.forEach { (category, categoryEntries) ->
                    item {
                        Text(
                            text = category,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            color = MaterialTheme.colorScheme.secondary,
                            modifier = Modifier.padding(vertical = 4.dp)
                        )
                    }

                    items(categoryEntries) { entry ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .combinedClickable(
                                    onClick = { onEditEntry(entry.id) },
                                    onLongClick = { onEditEntry(entry.id) }
                                ),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.5f)
                            )
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(entry.dish, fontWeight = FontWeight.SemiBold, fontSize = 15.sp)
                                    if (entry.description.isNotEmpty()) {
                                        Text(entry.description, fontSize = 12.sp, color = Color.Gray)
                                    }
                                    Text("${entry.quantity} x ₹${String.format("%.2f", entry.rate)}", fontSize = 13.sp)
                                }

                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        "₹${String.format("%.2f", entry.totalCost)}",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 16.sp,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    
                                    IconButton(onClick = { onEditEntry(entry.id) }) {
                                        Icon(Icons.Default.Edit, contentDescription = "Edit", tint = Color.Gray, modifier = Modifier.size(20.dp))
                                    }
                                    
                                    IconButton(
                                        onClick = {
                                            coroutineScope.launch {
                                                repository.deleteEntry(entry)
                                            }
                                        }
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete", tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(20.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

// Simple Snackbar Utility
object ScaffoldMessenger {
    fun showSnackbar(scope: kotlinx.coroutines.CoroutineScope, message: String) {
        // Simple console log or helper. We can hook into snackbars if needed, but Toast is simple too.
    }
}
