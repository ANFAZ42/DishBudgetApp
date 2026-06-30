package com.example.dishbudgetapp.ui.budget

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dishbudgetapp.data.Budget
import com.example.dishbudgetapp.data.Category
import com.example.dishbudgetapp.data.DataRepository
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@Composable
fun BudgetsTab(
    repository: DataRepository,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    val categories by repository.allCategories.collectAsState(initial = emptyList())
    val budgets by repository.allBudgets.collectAsState(initial = emptyList())

    // Date range for current week (Monday to Sunday)
    val (mondayStr, sundayStr) = remember {
        val cal = Calendar.getInstance()
        cal.firstDayOfWeek = Calendar.MONDAY
        cal.set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val start = dateFormat.format(cal.time)
        cal.add(Calendar.DAY_OF_MONTH, 6)
        val end = dateFormat.format(cal.time)
        Pair(start, end)
    }

    val currentWeekEntries by repository.getEntriesInDateRange(mondayStr, sundayStr).collectAsState(initial = emptyList())

    // Group spends by category
    val currentWeekSpends = remember(currentWeekEntries) {
        currentWeekEntries.groupBy { it.category }.mapValues { it.value.sumOf { entry -> entry.totalCost } }
    }

    // Dialog state
    var selectedCategoryForLimit by remember { mutableStateOf<Category?>(null) }
    var limitInput by remember { mutableStateOf("") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text("Weekly Budget Goals", fontWeight = FontWeight.Bold, fontSize = 18.sp)
        Text(
            "Current Week: $mondayStr to $sundayStr",
            fontSize = 12.sp,
            color = Color.Gray
        )

        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(categories) { category ->
                val limit = budgets.find { it.category == category.name }?.weeklyLimit ?: 0.0
                val spend = currentWeekSpends[category.name] ?: 0.0

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(category.name, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                Text("Spend: $${String.format("%.2f", spend)} of $${String.format("%.2f", limit)}", fontSize = 13.sp)
                            }
                            
                            Button(
                                onClick = {
                                    selectedCategoryForLimit = category
                                    limitInput = if (limit > 0) limit.toString() else ""
                                },
                                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                            ) {
                                Text("Set Limit")
                            }
                        }

                        // Progress indicator
                        if (limit > 0) {
                            val ratio = (spend / limit).toFloat()
                            val progress = ratio.coerceIn(0f, 1f)
                            
                            val progressColor by animateColorAsState(
                                targetValue = when {
                                    ratio >= 1.0f -> Color(0xFFF44336) // Red
                                    ratio >= 0.8f -> Color(0xFFFFC107) // Amber
                                    else -> Color(0xFF4CAF50)          // Green
                                }
                            )

                            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                LinearProgressIndicator(
                                    progress = progress,
                                    color = progressColor,
                                    trackColor = Color.LightGray.copy(alpha = 0.3f),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(8.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                )
                                
                                val percent = ratio * 100
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text("${String.format("%.0f", percent)}% used", fontSize = 11.sp, color = progressColor, fontWeight = FontWeight.SemiBold)
                                    if (ratio >= 1.0f) {
                                        Text("Limit Exceeded!", fontSize = 11.sp, color = Color(0xFFF44336), fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        } else {
                            Text("No budget set for this category", fontSize = 12.sp, color = Color.Gray)
                        }
                    }
                }
            }
        }
    }

    // Set limit dialog
    selectedCategoryForLimit?.let { category ->
        AlertDialog(
            onDismissRequest = { selectedCategoryForLimit = null },
            title = { Text("Set Weekly Limit for ${category.name}") },
            text = {
                OutlinedTextField(
                    value = limitInput,
                    onValueChange = { limitInput = it },
                    label = { Text("Weekly Limit ($)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val limitVal = limitInput.toDoubleOrNull()
                        if (limitVal != null && limitVal >= 0) {
                            coroutineScope.launch {
                                repository.setBudget(Budget(category = category.name, weeklyLimit = limitVal))
                            }
                            selectedCategoryForLimit = null
                        }
                    }
                ) {
                    Text("Save")
                }
            },
            dismissButton = {
                TextButton(onClick = { selectedCategoryForLimit = null }) {
                    Text("Cancel")
                }
            }
        )
    }
}
