package com.example.dishbudgetapp.data

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.Dispatchers

interface DataRepository {
    // Categories
    val allCategories: Flow<List<Category>>
    suspend fun getCategoriesList(): List<Category>
    suspend fun insertCategory(category: Category): Long
    suspend fun deleteCategory(category: Category)

    // Entries
    val allEntries: Flow<List<Entry>>
    val allUniqueDishNames: Flow<List<String>>
    fun getEntriesForDate(date: String): Flow<List<Entry>>
    fun getEntriesInDateRange(startDate: String, endDate: String): Flow<List<Entry>>
    fun getEntriesByCategory(category: String): Flow<List<Entry>>
    fun searchEntriesByDish(query: String): Flow<List<Entry>>
    suspend fun getEntryById(id: Int): Entry?
    suspend fun insertEntry(entry: Entry): Long
    suspend fun updateEntry(entry: Entry)
    suspend fun deleteEntry(entry: Entry)
    suspend fun duplicateDay(sourceDate: String, targetDate: String)

    // Budgets
    val allBudgets: Flow<List<Budget>>
    fun getBudgetForCategory(category: String): Flow<Budget?>
    suspend fun setBudget(budget: Budget)
    suspend fun deleteBudget(budget: Budget)
}

class DefaultDataRepository(private val database: AppDatabase) : DataRepository {
    private val entryDao = database.entryDao()
    private val categoryDao = database.categoryDao()
    private val budgetDao = database.budgetDao()

    // Categories
    override val allCategories: Flow<List<Category>> = categoryDao.getAllCategoriesFlow()
    
    override suspend fun getCategoriesList(): List<Category> = withContext(Dispatchers.IO) {
        categoryDao.getAllCategories()
    }

    override suspend fun insertCategory(category: Category): Long = withContext(Dispatchers.IO) {
        categoryDao.insert(category)
    }

    override suspend fun deleteCategory(category: Category) = withContext(Dispatchers.IO) {
        categoryDao.delete(category)
    }

    // Entries
    override val allEntries: Flow<List<Entry>> = entryDao.getAllEntriesFlow()

    override val allUniqueDishNames: Flow<List<String>> = entryDao.getUniqueDishNamesFlow()

    override fun getEntriesForDate(date: String): Flow<List<Entry>> = entryDao.getEntriesForDateFlow(date)

    override fun getEntriesInDateRange(startDate: String, endDate: String): Flow<List<Entry>> =
        entryDao.getEntriesInDateRangeFlow(startDate, endDate)

    override fun getEntriesByCategory(category: String): Flow<List<Entry>> =
        entryDao.getEntriesByCategoryFlow(category)

    override fun searchEntriesByDish(query: String): Flow<List<Entry>> =
        entryDao.searchEntriesByDishFlow(query)

    override suspend fun getEntryById(id: Int): Entry? = withContext(Dispatchers.IO) {
        entryDao.getEntryById(id)
    }

    override suspend fun insertEntry(entry: Entry): Long = withContext(Dispatchers.IO) {
        entryDao.insert(entry)
    }

    override suspend fun updateEntry(entry: Entry) = withContext(Dispatchers.IO) {
        entryDao.update(entry)
    }

    override suspend fun deleteEntry(entry: Entry) = withContext(Dispatchers.IO) {
        entryDao.delete(entry)
    }

    override suspend fun duplicateDay(sourceDate: String, targetDate: String) = withContext(Dispatchers.IO) {
        val entries = entryDao.getEntriesForDate(sourceDate)
        val clonedEntries = entries.map { entry ->
            entry.copy(id = 0, date = targetDate)
        }
        entryDao.insertAll(clonedEntries)
    }

    // Budgets
    override val allBudgets: Flow<List<Budget>> = budgetDao.getAllBudgetsFlow()

    override fun getBudgetForCategory(category: String): Flow<Budget?> =
        budgetDao.getBudgetForCategoryFlow(category)

    override suspend fun setBudget(budget: Budget) = withContext(Dispatchers.IO) {
        budgetDao.insert(budget)
    }

    override suspend fun deleteBudget(budget: Budget) = withContext(Dispatchers.IO) {
        budgetDao.delete(budget)
    }
}
