package com.example.lab8.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.lab8.data.AppRepository
import com.example.lab8.data.Currency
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

// Moved from the View layer into ViewModel (no UI imports)
enum class SortOption(val label: String) {
    BY_NAME("За назвою"),
    BY_AMOUNT("За сумою")
}

// Task 4 — additional ViewModel for Grid tab
class GridViewModel(
    private val repository: AppRepository,
    preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val _isLoading = MutableStateFlow(true)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    private val _sortOption = MutableStateFlow(SortOption.BY_NAME)
    val sortOption: StateFlow<SortOption> = _sortOption.asStateFlow()

    val currency: StateFlow<Currency> = preferencesRepository.settings
        .map { it.currency }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), Currency.UAH)

    // Reactive sorted list, now backed by the database — derived state, no UI code
    val sortedItems: StateFlow<List<FinanceItem>> = combine(repository.items, _sortOption) { items, sort ->
        when (sort) {
            SortOption.BY_NAME   -> items.sortedBy { it.title }
            SortOption.BY_AMOUNT -> items.sortedByDescending { it.amount }
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    init {
        viewModelScope.launch {
            repository.items.first()
            _isLoading.value = false
        }
    }

    fun setSortOption(option: SortOption) {
        _sortOption.value = option
    }

    fun toggleFavorite(item: FinanceItem) {
        viewModelScope.launch { repository.toggleFavorite(item) }
    }

    companion object {
        fun factory(
            repository: AppRepository,
            preferencesRepository: UserPreferencesRepository
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    GridViewModel(repository, preferencesRepository) as T
            }
    }
}
