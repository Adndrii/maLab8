package com.example.lab8.data

import com.example.lab8.data.local.FinanceDao
import com.example.lab8.model.FinanceItem
import kotlinx.coroutines.flow.Flow

// Task 2 (Lab8) — Repository now sources from Room instead of an in-memory
// list; it exposes Flow<List<FinanceItem>> so the UI reacts automatically
// to every insert/delete/favorite-toggle, including across app restarts.
class AppRepository(private val dao: FinanceDao) {

    val items: Flow<List<FinanceItem>> = dao.getAll()

    // Task 4 (Lab8) — write the starter dataset once; on every later launch
    // the table is already non-empty so nothing is re-inserted.
    suspend fun seedIfEmpty() {
        if (dao.count() == 0) {
            dao.insertAll(initialItems)
        }
    }

    suspend fun addItem(title: String, amount: Double, isExpense: Boolean, description: String, date: String) {
        dao.insert(
            FinanceItem(
                title = title,
                amount = amount,
                isExpense = isExpense,
                description = description,
                date = date
            )
        )
    }

    suspend fun deleteItem(item: FinanceItem) = dao.delete(item)

    // Task 3 (Lab8) — favorite flag lives in the database row, not in ViewModel state
    suspend fun toggleFavorite(item: FinanceItem) = dao.setFavorite(item.id, !item.isFavorite)

    fun getFilterCategories(): List<String> = listOf("Всі", "Витрати", "Доходи", "Обрані")

    // Returns up to 3 items of the same type (income/expense) excluding the given item
    fun getRelatedItems(items: List<FinanceItem>, item: FinanceItem): List<FinanceItem> =
        items.filter { it.isExpense == item.isExpense && it.id != item.id }.take(3)

    companion object {
        private val initialItems = listOf(
            FinanceItem(1,  "Зарплата",            15000.0, false, "Основна зарплата за місяць",          "01.06.2026"),
            FinanceItem(2,  "Фріланс",              3500.0, false, "Оплата за веб-проєкт",                 "03.06.2026"),
            FinanceItem(3,  "Продукти",              850.0, true,  "Щотижневий похід до супермаркету",     "04.06.2026"),
            FinanceItem(4,  "Комунальні послуги",   1200.0, true,  "Оплата електрики, води та газу",       "05.06.2026"),
            FinanceItem(5,  "Кафе та ресторани",     430.0, true,  "Обід з колегами",                      "06.06.2026"),
            FinanceItem(6,  "Транспорт",             320.0, true,  "Місячний проїзний квиток",             "07.06.2026"),
            FinanceItem(7,  "Стипендія",            2800.0, false, "Академічна стипендія",                 "10.06.2026"),
            FinanceItem(8,  "Одяг",                 1600.0, true,  "Літній одяг",                          "11.06.2026"),
            FinanceItem(9,  "Повернення боргу",      500.0, false, "Повернення від друга",                 "12.06.2026"),
            FinanceItem(10, "Розваги",               760.0, true,  "Кіно та концерт",                      "13.06.2026"),
            FinanceItem(11, "Подарунок",            1000.0, false, "Подарунок на день народження",         "14.06.2026"),
            FinanceItem(12, "Аптека",                280.0, true,  "Ліки та вітаміни",                     "14.06.2026")
        )
    }
}
