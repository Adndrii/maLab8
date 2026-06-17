package com.example.lab8.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.example.lab8.model.FinanceItem
import kotlinx.coroutines.flow.Flow

// Task 2 (Lab8) — Room verifies every @Query against the entity schema at
// compile time, so a typo in a column name fails the build, not at runtime.
@Dao
interface FinanceDao {

    @Query("SELECT * FROM finance_items ORDER BY id")
    fun getAll(): Flow<List<FinanceItem>>

    @Query("SELECT COUNT(*) FROM finance_items")
    suspend fun count(): Int

    @Insert
    suspend fun insert(item: FinanceItem)

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(items: List<FinanceItem>)

    @Delete
    suspend fun delete(item: FinanceItem)

    // Task 3 (Lab8) — favorite flag is updated directly in the database,
    // not held as separate ViewModel state.
    @Query("UPDATE finance_items SET isFavorite = :isFavorite WHERE id = :id")
    suspend fun setFavorite(id: Int, isFavorite: Boolean)
}
