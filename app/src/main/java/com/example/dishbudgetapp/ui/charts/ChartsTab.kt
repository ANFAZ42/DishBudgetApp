package com.example.dishbudgetapp.ui.charts

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.dishbudgetapp.data.DataRepository
import com.example.dishbudgetapp.ui.components.CustomDatePickerButton
import com.example.dishbudgetapp.ui.components.GlassCard
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Beautiful colors for charts
val ChartColors = listOf(
    Color(0xFF6750A4), // Primary Purple
    Color(0xFF03DAC5), // Teal
    Color(0xFFF44336), // Red
    Color(0xFFFFC107), // Amber
    Color(0xFF2196F3), // Blue
    Color(0xFF9C27B0), // Purple
    Color(0xFF4CAF50), // Green
    Color(0xFFE91E63), // Pink
    Color(0xFF9E9E9E)  // Gray
)

@OptIn(ExperimentalTextApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ChartsTab(
    repository: DataRepository,
    modifier: Modifier = Modifier
) {
    val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    
    // Default filter: last 30 days
    var startDateStr by remember {
        val date = Date(System.currentTimeMillis() - 30L * 24 * 60 * 60 * 1000)
        mutableStateOf(dateFormat.format(date))
    }
    var endDateStr by remember { mutableStateOf(dateFormat.format(Date())) }

    val entries by repository.getEntriesInDateRange(startDateStr, endDateStr).collectAsState(initial = emptyList())
    val textMeasurer = rememberTextMeasurer()

    // Calculate category summary
    val categoryTotals = remember(entries) {
        entries.groupBy { it.category }
            .mapValues { it.value.sumOf { entry -> entry.totalCost } }
            .toList()
            .sortedByDescending { it.second }
    }

    val grandTotal = categoryTotals.sumOf { it.second }

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // Date Pickers for Charts Filter
        GlassCard {
            Text("Date Filter", fontWeight = FontWeight.Bold, fontSize = 15.sp, modifier = Modifier.padding(bottom = 8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Start Date", fontSize = 12.sp, color = Color.Gray)
                    CustomDatePickerButton(selectedDate = startDateStr, onDateSelected = { startDateStr = it }, modifier = Modifier.fillMaxWidth())
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text("End Date", fontSize = 12.sp, color = Color.Gray)
                    CustomDatePickerButton(selectedDate = endDateStr, onDateSelected = { endDateStr = it }, modifier = Modifier.fillMaxWidth())
                }
            }
        }

        if (categoryTotals.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(300.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("No data available for charts in this range.", color = Color.Gray)
            }
        } else {
            // 1. Donut / Pie Chart Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text("Category Share (Pie Chart)", fontWeight = FontWeight.Bold, fontSize = 16.sp, modifier = Modifier.align(Alignment.Start))
                    
                    Box(
                        modifier = Modifier
                            .size(200.dp)
                            .padding(8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            var startAngle = -90f
                            categoryTotals.forEachIndexed { index, (_, total) ->
                                val sweepAngle = ((total / grandTotal) * 360f).toFloat()
                                val color = ChartColors[index % ChartColors.size]
                                
                                drawArc(
                                    color = color,
                                    startAngle = startAngle,
                                    sweepAngle = sweepAngle,
                                    useCenter = false,
                                    size = size,
                                    style = Stroke(width = 30.dp.toPx())
                                )
                                startAngle += sweepAngle
                            }
                        }
                        
                        // Text in the center of Donut
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Total", fontSize = 14.sp, color = Color.Gray)
                            Text("$${String.format("%.2f", grandTotal)}", fontSize = 18.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                    }

                    // Legend
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        categoryTotals.forEachIndexed { index, (category, total) ->
                            val color = ChartColors[index % ChartColors.size]
                            val percent = (total / grandTotal) * 100
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .clip(CircleShape)
                                            .background(color)
                                    )
                                    Text(category, fontSize = 13.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                                Text("$${String.format("%.2f", total)} (${String.format("%.1f", percent)}%)", fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            }

            // 2. Bar Chart Card
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text("Category Spends (Bar Chart)", fontWeight = FontWeight.Bold, fontSize = 16.sp)

                    val maxVal = categoryTotals.maxOf { it.second }
                    
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .padding(horizontal = 8.dp)
                    ) {
                        val canvasWidth = size.width
                        val canvasHeight = size.height
                        
                        val bottomLabelGap = 40.dp.toPx()
                        val chartHeight = canvasHeight - bottomLabelGap
                        
                        val barCount = categoryTotals.size
                        val barWidth = (canvasWidth / barCount) * 0.5f
                        val spacing = (canvasWidth / barCount) * 0.5f

                        // Draw Gridlines and axis Y labels
                        val gridCount = 4
                        for (i in 0..gridCount) {
                            val ratio = i.toFloat() / gridCount
                            val y = chartHeight - (ratio * chartHeight)
                            val gridVal = ratio * maxVal

                            drawLine(
                                color = Color.LightGray.copy(alpha = 0.5f),
                                start = Offset(0f, y),
                                end = Offset(canvasWidth, y),
                                strokeWidth = 1.dp.toPx()
                            )
                            
                            drawContext.canvas.nativeCanvas.drawText(
                                "$${String.format("%.0f", gridVal)}",
                                10f,
                                y - 5f,
                                android.graphics.Paint().apply {
                                    color = android.graphics.Color.GRAY
                                    textSize = 10.dp.toPx()
                                }
                            )
                        }

                        // Draw Bars
                        categoryTotals.forEachIndexed { index, (category, total) ->
                            val barHeight = ((total / maxVal) * chartHeight).toFloat()
                            val color = ChartColors[index % ChartColors.size]
                            
                            val x = (index * (barWidth + spacing)) + (spacing / 2)
                            val y = chartHeight - barHeight

                            // Draw rounded bar rect
                            drawRoundRect(
                                color = color,
                                topLeft = Offset(x, y),
                                size = Size(barWidth, barHeight),
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(6.dp.toPx())
                            )

                            // Category label at bottom
                            val categoryText = if (category.length > 8) category.substring(0, 6) + ".." else category
                            drawContext.canvas.nativeCanvas.drawText(
                                categoryText,
                                x + (barWidth / 2) - 15f,
                                chartHeight + 20.dp.toPx(),
                                android.graphics.Paint().apply {
                                    setColor(android.graphics.Color.BLACK)
                                    textSize = 11.dp.toPx()
                                    textAlign = android.graphics.Paint.Align.CENTER
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
