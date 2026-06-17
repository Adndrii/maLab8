package com.example.lab8

import android.app.Application
import com.example.lab8.data.AppRepository
import com.example.lab8.data.UserPreferencesRepository
import com.example.lab8.data.local.AppDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

// Task 2/4 (Lab8) — single process-wide owner of the database and the
// preferences store; ViewModels never construct these themselves, they read
// the already-built instances through this class (see screen call sites).
class FinanceApplication : Application() {

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: AppDatabase by lazy { AppDatabase.getInstance(this) }
    val repository: AppRepository by lazy { AppRepository(database.financeDao()) }
    val preferencesRepository: UserPreferencesRepository by lazy { UserPreferencesRepository(this) }

    override fun onCreate() {
        super.onCreate()
        // Task 4 (Lab8) — seed once; subsequent launches see only the
        // user's actual data, including their edits/deletions/favorites.
        applicationScope.launch { repository.seedIfEmpty() }
    }
}
