package com.example.lab8.data

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "user_prefs")

// Task 1 (Lab8) — default sort order applied to the list screen (Task 5)
enum class SortMode(val label: String) {
    BY_DATE("За датою"),
    BY_AMOUNT("За сумою"),
    BY_NAME("За назвою")
}

// Task 1 (Lab8) — second persisted setting: unit used to display amounts
enum class Currency(val label: String, val symbol: String) {
    UAH("Гривня (UAH)", "грн"),
    USD("Долар (USD)", "$"),
    EUR("Євро (EUR)", "€")
}

data class UserSettings(
    val userName: String?,
    val sortMode: SortMode = SortMode.BY_DATE,
    val currency: Currency = Currency.UAH
)

// Task 1 (Lab8) — DataStore Preferences with explicitly typed keys, read
// reactively through a Flow (no SharedPreferences listeners required).
class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val USER_NAME = stringPreferencesKey("user_name")
        val SORT_MODE = stringPreferencesKey("sort_mode")
        val CURRENCY = stringPreferencesKey("currency")
    }

    val settings: Flow<UserSettings> = context.dataStore.data.map { prefs ->
        UserSettings(
            userName = prefs[Keys.USER_NAME],
            sortMode = prefs[Keys.SORT_MODE]?.let { runCatching { SortMode.valueOf(it) }.getOrNull() }
                ?: SortMode.BY_DATE,
            currency = prefs[Keys.CURRENCY]?.let { runCatching { Currency.valueOf(it) }.getOrNull() }
                ?: Currency.UAH
        )
    }

    suspend fun setUserName(name: String) {
        context.dataStore.edit { it[Keys.USER_NAME] = name }
    }

    suspend fun setSortMode(mode: SortMode) {
        context.dataStore.edit { it[Keys.SORT_MODE] = mode.name }
    }

    suspend fun setCurrency(currency: Currency) {
        context.dataStore.edit { it[Keys.CURRENCY] = currency.name }
    }
}
