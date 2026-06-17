package com.example.lab8.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// Task 2 (Lab8) — this is now the Room table row, not just an in-memory model.
// id = 0 lets Room auto-assign a row id for items added by the user at runtime;
// seed data below supplies its own explicit ids.
@Entity(tableName = "finance_items")
data class FinanceItem(
    @PrimaryKey(autoGenerate = true)
    val id: Int = 0,
    val title: String,
    val amount: Double,
    val isExpense: Boolean,
    val description: String,
    val date: String,
    val isFavorite: Boolean = false
)
