package com.example.dishbudgetapp.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "Budget")
data class Budget(
    @PrimaryKey val category: String, // Matches the Category name
    val weeklyLimit: Double
)
