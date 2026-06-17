package com.example.lab8.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalance
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.lab8.FinanceApplication
import com.example.lab8.navigation.Screen
import com.example.lab8.ui.theme.AppTheme
import com.example.lab8.ui.theme.ThemePreviews
import com.example.lab8.viewmodel.PreferencesViewModel

// remember here is allowed — userName is a UI/navigation concern, not business data
@Composable
fun OnboardingScreen(navController: NavController) {
    val app = LocalContext.current.applicationContext as FinanceApplication
    val preferencesViewModel: PreferencesViewModel =
        viewModel(factory = PreferencesViewModel.factory(app.preferencesRepository))

    var userName by remember { mutableStateOf("") }

    val savedStateHandle = navController.currentBackStackEntry?.savedStateHandle
    val nameFlow = savedStateHandle?.getStateFlow("userName", "")
    val nameFromBack by (nameFlow?.collectAsState() ?: remember { mutableStateOf("") })

    LaunchedEffect(nameFromBack) {
        if (nameFromBack.isNotBlank()) userName = nameFromBack
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(
            modifier = Modifier
                .size(120.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.AccountBalance,
                contentDescription = "Логотип",
                modifier = Modifier.size(64.dp),
                tint = MaterialTheme.colorScheme.primary
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Фінансовий\nПланувальник",
            style = MaterialTheme.typography.headlineLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Плануйте доходи, контролюйте витрати,\nдосягайте фінансових цілей",
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(40.dp))

        if (userName.isNotBlank()) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)
            ) {
                Text(
                    text = "Вітаємо, $userName!",
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    textAlign = TextAlign.Center,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
            Spacer(modifier = Modifier.height(16.dp))
        }

        OutlinedButton(
            onClick = { navController.navigate(Screen.EnterName.route) },
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(if (userName.isBlank()) "Ввести ім'я" else "Змінити ім'я")
        }

        Spacer(modifier = Modifier.height(12.dp))

        Button(
            onClick = {
                // Task 1 (Lab8) — persisted once here so onboarding is skipped on next launch
                preferencesViewModel.setUserName(userName)
                navController.navigate(Screen.Main.route) {
                    popUpTo(Screen.Onboarding.route) { inclusive = true }
                }
            },
            modifier = Modifier.fillMaxWidth(),
            enabled = userName.isNotBlank()
        ) {
            Text(if (userName.isNotBlank()) "Привіт, $userName! Розпочати" else "Розпочати")
        }
    }
}

@ThemePreviews
@Composable
fun OnboardingPreview() {
    AppTheme { OnboardingScreen(navController = rememberNavController()) }
}
