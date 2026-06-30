package com.example.dishbudgetapp.ui.add

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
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
import androidx.compose.ui.res.painterResource
import com.example.dishbudgetapp.R
import com.example.dishbudgetapp.data.Category
import com.example.dishbudgetapp.data.DataRepository
import com.example.dishbudgetapp.data.Entry
import com.example.dishbudgetapp.ui.components.CustomDatePickerButton
import com.example.dishbudgetapp.ui.components.QuantityStepper
import com.example.dishbudgetapp.ui.components.GeminiBackground
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditEntryScreen(
    repository: DataRepository,
    entryId: Int? = null,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    
    // Form fields
    val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    var date by remember { mutableStateOf(dateFormat.format(Date())) }
    var selectedCategory by remember { mutableStateOf("") }
    var dish by remember { mutableStateOf("") }
    var quantity by remember { mutableStateOf(1) }
    var rate by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }

    val categories by repository.allCategories.collectAsState(initial = emptyList())
    val allUniqueDishes by repository.allUniqueDishNames.collectAsState(initial = emptyList())
    
    val filteredDishes = remember(dish, allUniqueDishes) {
        if (dish.length >= 1) {
            allUniqueDishes.filter { it.contains(dish, ignoreCase = true) && it.equals(dish, ignoreCase = true).not() }
        } else {
            emptyList()
        }
    }
    var isSuggestionsExpanded by remember { mutableStateOf(false) }

    var showAddCategoryDialog by remember { mutableStateOf(false) }
    var newCategoryName by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    // Load entry if editing
    LaunchedEffect(entryId) {
        if (entryId != null) {
            val entry = repository.getEntryById(entryId)
            if (entry != null) {
                date = entry.date
                selectedCategory = entry.category
                dish = entry.dish
                quantity = entry.quantity
                rate = entry.rate.toString()
                description = entry.description
            }
        }
    }

    // Default select first category if empty
    LaunchedEffect(categories, selectedCategory) {
        if (selectedCategory.isEmpty() && categories.isNotEmpty()) {
            selectedCategory = categories.first().name
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { 
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            painter = painterResource(id = R.drawable.ic_logo),
                            contentDescription = null,
                            modifier = Modifier.size(24.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            if (entryId == null) "Add Entry" else "Edit Entry",
                            fontWeight = FontWeight.Bold
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(imageVector = Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color.Transparent,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        },
        containerColor = Color.Transparent
    ) { innerPadding ->
        GeminiBackground {
            Column(
                modifier = modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
            // Date Picker Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Select Date", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                CustomDatePickerButton(selectedDate = date, onDateSelected = { date = it })
            }

            Divider()

            // Dish Name Field
            Box(modifier = Modifier.fillMaxWidth()) {
                ExposedDropdownMenuBox(
                    expanded = isSuggestionsExpanded && filteredDishes.isNotEmpty(),
                    onExpandedChange = { isSuggestionsExpanded = it },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    OutlinedTextField(
                        value = dish,
                        onValueChange = {
                            dish = it
                            isSuggestionsExpanded = true
                        },
                        label = { Text("Dish Name") },
                        placeholder = { Text("e.g. Chicken Caesar Salad") },
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryEditable, true),
                        singleLine = true
                    )

                    ExposedDropdownMenu(
                        expanded = isSuggestionsExpanded && filteredDishes.isNotEmpty(),
                        onDismissRequest = { isSuggestionsExpanded = false },
                        modifier = Modifier.background(MaterialTheme.colorScheme.surface)
                    ) {
                        filteredDishes.forEach { suggestion ->
                            DropdownMenuItem(
                                text = { Text(suggestion) },
                                onClick = {
                                    dish = suggestion
                                    isSuggestionsExpanded = false
                                },
                                contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                            )
                        }
                    }
                }
            }

            // Category section
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Category", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    TextButton(onClick = { showAddCategoryDialog = true }) {
                        Text("+ Add Category")
                    }
                }
                
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(categories) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat.name,
                            onClick = { selectedCategory = cat.name },
                            label = { Text(cat.name) },
                            leadingIcon = if (selectedCategory == cat.name) {
                                { Icon(Icons.Default.Check, contentDescription = null, modifier = Modifier.size(16.dp)) }
                            } else null
                        )
                    }
                }
            }

            // Quantity & Rate
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Quantity", fontWeight = FontWeight.Bold)
                    QuantityStepper(quantity = quantity, onQuantityChange = { quantity = it })
                }

                Column(modifier = Modifier.weight(1f)) {
                    OutlinedTextField(
                        value = rate,
                        onValueChange = { rate = it },
                        label = { Text("Rate (₹)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }

            // Description
            OutlinedTextField(
                value = description,
                onValueChange = { description = it },
                label = { Text("Description (Optional)") },
                placeholder = { Text("e.g. Purchased from Diner, extra cheese") },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth(),
                minLines = 3
            )

            // Calculations Display
            val totalCost = (rate.toDoubleOrNull() ?: 0.0) * quantity
            if (totalCost > 0.0) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f))
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp).fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Calculated Total:", fontWeight = FontWeight.Bold)
                        Text("₹${String.format("%.2f", totalCost)}", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                    }
                }
            }

            // Error display
            errorMessage?.let {
                Text(it, color = MaterialTheme.colorScheme.error, fontWeight = FontWeight.SemiBold)
            }

            Spacer(modifier = Modifier.weight(1f))

            // Save Button
            Button(
                onClick = {
                    if (dish.isBlank()) {
                        errorMessage = "Dish name cannot be empty"
                        return@Button
                    }
                    val rateVal = rate.toDoubleOrNull()
                    if (rateVal == null || rateVal <= 0) {
                        errorMessage = "Please enter a valid positive rate"
                        return@Button
                    }
                    errorMessage = null

                    coroutineScope.launch {
                        val entry = Entry(
                            id = entryId ?: 0,
                            date = date,
                            category = selectedCategory,
                            dish = dish.trim(),
                            quantity = quantity,
                            rate = rateVal,
                            description = description.trim()
                        )
                        if (entryId == null) {
                            repository.insertEntry(entry)
                        } else {
                            repository.updateEntry(entry)
                        }
                        onBack()
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(24.dp)
            ) {
                Text("Save Entry", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
        }
    }
}

    // Add Category Dialog
    if (showAddCategoryDialog) {
        AlertDialog(
            onDismissRequest = { showAddCategoryDialog = false },
            title = { Text("Add Custom Category") },
            text = {
                OutlinedTextField(
                    value = newCategoryName,
                    onValueChange = { newCategoryName = it },
                    label = { Text("Category Name") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (newCategoryName.isNotBlank()) {
                            val catName = newCategoryName.trim()
                            coroutineScope.launch {
                                repository.insertCategory(Category(name = catName, isDefault = false))
                                selectedCategory = catName
                            }
                            newCategoryName = ""
                            showAddCategoryDialog = false
                        }
                    }
                ) {
                    Text("Add")
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddCategoryDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
