package com.example.dishbudgetapp.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface EntryDao {
    @Query("SELECT * FROM Entry ORDER BY date DESC, id DESC")
    fun getAllEntriesFlow(): Flow<List<Entry>>

    @Query("SELECT * FROM Entry WHERE id = :id LIMIT 1")
    suspend fun getEntryById(id: Int): Entry?

    @Query("SELECT * FROM Entry WHERE date = :date ORDER BY id ASC")
    suspend fun getEntriesForDate(date: String): List<Entry>

    @Query("SELECT * FROM Entry WHERE date = :date ORDER BY id ASC")
    fun getEntriesForDateFlow(date: String): Flow<List<Entry>>

    @Query("SELECT * FROM Entry WHERE date BETWEEN :startDate AND :endDate ORDER BY date DESC, id DESC")
    fun getEntriesInDateRangeFlow(startDate: String, endDate: String): Flow<List<Entry>>

    @Query("SELECT * FROM Entry WHERE category = :category ORDER BY date DESC, id DESC")
    fun getEntriesByCategoryFlow(category: String): Flow<List<Entry>>

    @Query("SELECT * FROM Entry WHERE dish LIKE '%' || :query || '%' ORDER BY date DESC, id DESC")
    fun searchEntriesByDishFlow(query: String): Flow<List<Entry>>

    @Query("SELECT DISTINCT dish FROM Entry ORDER BY dish ASC")
    fun getUniqueDishNamesFlow(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(entry: Entry): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entries: List<Entry>)

    @Update
    suspend fun update(entry: Entry)

    @Delete
    suspend fun delete(entry: Entry)
}

@Dao
interface CategoryDao {
    @Query("SELECT * FROM Category ORDER BY id ASC")
    fun getAllCategoriesFlow(): Flow<List<Category>>

    @Query("SELECT * FROM Category ORDER BY id ASC")
    suspend fun getAllCategories(): List<Category>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(category: Category): Long

    @Delete
    suspend fun delete(category: Category)
}

@Dao
interface BudgetDao {
    @Query("SELECT * FROM Budget")
    fun getAllBudgetsFlow(): Flow<List<Budget>>

    @Query("SELECT * FROM Budget WHERE category = :category")
    fun getBudgetForCategoryFlow(category: String): Flow<Budget?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(budget: Budget)

    @Delete
    suspend fun delete(budget: Budget)
}
