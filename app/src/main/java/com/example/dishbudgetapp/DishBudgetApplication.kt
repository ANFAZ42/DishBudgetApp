package com.example.dishbudgetapp

import android.app.Application
import com.example.dishbudgetapp.data.AppDatabase
import com.example.dishbudgetapp.data.DefaultDataRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob

class DishBudgetApplication : Application() {
    val applicationScope = CoroutineScope(SupervisorJob())
    val database by lazy { AppDatabase.getDatabase(this, applicationScope) }
    val repository by lazy { DefaultDataRepository(database) }
}
