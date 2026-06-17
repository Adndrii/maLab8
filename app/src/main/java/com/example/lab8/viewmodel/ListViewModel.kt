package com.example.lab8.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.lab8.data.AppRepository
import com.example.lab8.data.Currency
import com.example.lab8.data.SortMode
import com.example.lab8.data.UserPreferencesRepository
import com.example.lab8.model.FinanceItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

// Task 2 — ViewModel for List screen: no UI framework imports
class ListViewModel(
    private val repository: AppRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _filterState = MutableStateFlow("Всі")
    val filterState: StateFlow<String> = _filterState.asStateFlow()

    val filterCategories: List<String> = repository.getFilterCategories()

    // Task 5 (Lab8) — currency comes from persisted settings, read here so
    // the View doesn't need its own DataStore access
    val currency: StateFlow<Currency> = preferencesRepository.settings
        .map { it.currency }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Currency.UAH)

    // Task 5 (Lab8) — category filter + persisted default sort mode both
    // drive the final list reactively; favorites are read straight from the
    // database row (Task 3), not from separate in-memory state (cf. Lab4)
    val filteredItems: StateFlow<List<FinanceItem>> =
        combine(repository.items, _filterState, preferencesRepository.settings) { items, filter, settings ->
            val filtered = when (filter) {
                "Витрати" -> items.filter { it.isExpense }
                "Доходи"  -> items.filter { !it.isExpense }
                "Обрані"  -> items.filter { it.isFavorite }
                else       -> items
            }
            when (settings.sortMode) {
                SortMode.BY_DATE   -> filtered.sortedBy { it.date }
                SortMode.BY_AMOUNT -> filtered.sortedByDescending { it.amount }
                SortMode.BY_NAME   -> filtered.sortedBy { it.title }
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    init {
        // Task 4 (Lab8) — loading now reflects the first real DB emission,
        // not an artificial delay
        viewModelScope.launch {
            repository.items.first()
            _isLoading.value = false
        }
    }

    fun setFilter(filter: String) {
        _filterState.value = filter
    }

    fun toggleFavorite(item: FinanceItem) {
        viewModelScope.launch { repository.toggleFavorite(item) }
    }

    fun deleteItem(item: FinanceItem) {
        viewModelScope.launch { repository.deleteItem(item) }
    }

    fun addItem(title: String, amount: Double, isExpense: Boolean) {
        val today = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date())
        viewModelScope.launch {
            repository.addItem(
                title = title,
                amount = amount,
                isExpense = isExpense,
                description = "Додано користувачем",
                date = today
            )
        }
    }

    companion object {
        fun factory(
            repository: AppRepository,
            preferencesRepository: UserPreferencesRepository
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    ListViewModel(repository, preferencesRepository) as T
            }
    }
}
