package com.example.dishbudgetapp

import androidx.compose.runtime.Composable
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.dishbudgetapp.data.DataRepository
import com.example.dishbudgetapp.ui.add.AddEditEntryScreen
import com.example.dishbudgetapp.ui.main.MainDashboard

@Composable
fun MainNavigation(repository: DataRepository) {
  val backStack = rememberNavBackStack(Main)

  NavDisplay(
    backStack = backStack,
    onBack = { backStack.removeLastOrNull() },
    entryProvider =
      entryProvider {
        entry<Main> {
          MainDashboard(
            repository = repository,
            onAddEntryClick = { backStack.add(AddEditEntry(null)) },
            onEditEntryClick = { id -> backStack.add(AddEditEntry(id)) }
          )
        }
        entry<AddEditEntry> { key ->
          AddEditEntryScreen(
            repository = repository,
            entryId = key.entryId,
            onBack = { backStack.removeLastOrNull() }
          )
        }
      },
  )
}
