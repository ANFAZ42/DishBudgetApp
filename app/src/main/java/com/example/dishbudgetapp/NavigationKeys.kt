package com.example.dishbudgetapp

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable data object Main : NavKey

@Serializable data class AddEditEntry(val entryId: Int? = null) : NavKey

