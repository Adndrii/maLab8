package com.example.lab8.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.lab8.data.AppRepository
import com.example.lab8.data.Currency
import com.example.lab8.data.UserPreferencesRepository
import com.example.lab8.model.FinanceItem
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Task 3 — sealed interface models all possible UI states (no UI imports)
sealed interface DetailUiState {
    data object Loading : DetailUiState
    data class Success(
        val item: FinanceItem,
        val relatedItems: List<FinanceItem>,
        val categoryTotal: Double,
        val currency: Currency
    ) : DetailUiState
    data class Error(val message: String) : DetailUiState
}

class DetailViewModel(
    private val itemId: Int,
    private val repository: AppRepository,
    preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    // Task 8 (Lab8) — derived straight from the DB Flow, so a favorite toggle
    // made on the List screen is reflected here too without a manual reload
    val uiState: StateFlow<DetailUiState> =
        combine(repository.items, preferencesRepository.settings) { items, settings ->
            val item = items.find { it.id == itemId }
            if (item != null) {
                val related = repository.getRelatedItems(items, item)
                val categoryTotal = items
                    .filter { it.isExpense == item.isExpense }
                    .sumOf { it.amount }
                DetailUiState.Success(item, related, categoryTotal, settings.currency)
            } else {
                DetailUiState.Error("Операцію з id=$itemId не знайдено")
            }
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = DetailUiState.Loading
        )

    fun toggleFavorite() {
        val state = uiState.value
        if (state is DetailUiState.Success) {
            viewModelScope.launch { repository.toggleFavorite(state.item) }
        }
    }

    // Factory required to pass itemId via constructor (Task 3)
    companion object {
        fun factory(
            itemId: Int,
            repository: AppRepository,
            preferencesRepository: UserPreferencesRepository
        ): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    DetailViewModel(itemId, repository, preferencesRepository) as T
            }
    }
}
