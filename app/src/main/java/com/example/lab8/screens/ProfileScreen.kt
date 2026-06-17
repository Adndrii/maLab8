package com.example.lab8.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lab8.FinanceApplication
import com.example.lab8.data.Currency
import com.example.lab8.data.SortMode
import com.example.lab8.data.UserSettings
import com.example.lab8.ui.theme.AppTheme
import com.example.lab8.ui.theme.ThemePreviews
import com.example.lab8.viewmodel.PreferencesViewModel

// Task 1 (Lab8) — third tab expanded from a plain profile into a settings
// screen: username plus two persisted parameters (sort mode, currency)
@Composable
fun ProfileScreen(
    viewModel: PreferencesViewModel,
    modifier: Modifier = Modifier
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val current = settings ?: UserSettings(userName = null)
    val userName = current.userName.orEmpty()

    Column(
        modifier = modifier.fillMaxSize().padding(24.dp).verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Box(
            modifier = Modifier.size(90.dp).clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Filled.Person, contentDescription = "Аватар",
                modifier = Modifier.size(52.dp), tint = MaterialTheme.colorScheme.primary)
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = userName.ifBlank { "Користувач" },
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(24.dp))

        // Task 1 (Lab8) — every keystroke is persisted to DataStore via the ViewModel
        OutlinedTextField(
            value = userName,
            onValueChange = { viewModel.setUserName(it) },
            label = { Text("Ім'я користувача") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(32.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(16.dp))

        Text("Налаштування", style = MaterialTheme.typography.titleMedium, modifier = Modifier.fillMaxWidth())
        Spacer(modifier = Modifier.height(12.dp))

        SettingsSection(title = "Сортування списку за замовчуванням") {
            SortMode.entries.forEach { mode ->
                FilterChip(
                    selected = current.sortMode == mode,
                    onClick = { viewModel.setSortMode(mode) },
                    label = { Text(mode.label) }
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        SettingsSection(title = "Валюта відображення сум") {
            Currency.entries.forEach { currency ->
                FilterChip(
                    selected = current.currency == currency,
                    onClick = { viewModel.setCurrency(currency) },
                    label = { Text(currency.label) }
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(16.dp))

        Text(
            "Про застосунок",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(12.dp))

        Card(
            modifier = Modifier.fillMaxWidth(),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                ProfileInfoRow("Назва",       "Фінансовий Планувальник")
                HorizontalDivider()
                ProfileInfoRow("Версія",      "1.0.0")
                HorizontalDivider()
                ProfileInfoRow("Розробник",   "Лабораторна робота №8")
                HorizontalDivider()
                ProfileInfoRow("Архітектура", "MVVM + Room + DataStore")
                HorizontalDivider()
                ProfileInfoRow("Платформа",   "Android (Jetpack Compose)")
            }
        }
    }
}

@Composable
private fun SettingsSection(title: String, content: @Composable () -> Unit) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            title,
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(8.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            content()
        }
    }
}

@Composable
private fun ProfileInfoRow(label: String, value: String) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, style = MaterialTheme.typography.titleSmall)
    }
}

@ThemePreviews
@Composable
fun ProfileScreenPreview() {
    val app = LocalContext.current.applicationContext as FinanceApplication
    AppTheme {
        ProfileScreen(viewModel = viewModel(factory = PreferencesViewModel.factory(app.preferencesRepository)))
    }
}
