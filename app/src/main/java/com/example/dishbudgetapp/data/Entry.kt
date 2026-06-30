package com.example.dishbudgetapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "Entry")
data class Entry(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val date: String, // YYYY-MM-DD
    val category: String,
    val dish: String,
    val quantity: Int = 1,
    val rate: Double = 0.0,
    val description: String = ""
) {
    val totalCost: Double
        get() = quantity * rate
}
