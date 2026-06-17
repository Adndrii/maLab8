package com.example.lab8.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.lab8.data.Currency
import com.example.lab8.data.SortMode
import com.example.lab8.data.UserPreferencesRepository
import com.example.lab8.data.UserSettings
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

// Shared by SplashScreen (decide start destination), OnboardingScreen
// (persist name on first run) and the Settings tab (read/write all three
// settings). `settings` is null only until DataStore emits its first value.
class PreferencesViewModel(private val repository: UserPreferencesRepository) : ViewModel() {

    val settings: StateFlow<UserSettings?> = repository.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    fun setUserName(name: String) {
        viewModelScope.launch { repository.setUserName(name) }
    }

    fun setSortMode(mode: SortMode) {
        viewModelScope.launch { repository.setSortMode(mode) }
    }

    fun setCurrency(currency: Currency) {
        viewModelScope.launch { repository.setCurrency(currency) }
    }

    companion object {
        fun factory(repository: UserPreferencesRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T =
                    PreferencesViewModel(repository) as T
            }
    }
}
