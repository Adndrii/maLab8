package com.example.lab8.screens

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.lab8.FinanceApplication
import com.example.lab8.navigation.Screen
import com.example.lab8.viewmodel.PreferencesViewModel

// Task 1 (Lab8) — onboarding is shown only when no name has been saved yet;
// this screen reads DataStore once and routes accordingly, replacing the
// always-show-onboarding behaviour from Lab5.
@Composable
fun SplashScreen(navController: NavController) {
    val app = LocalContext.current.applicationContext as FinanceApplication
    val viewModel: PreferencesViewModel = viewModel(factory = PreferencesViewModel.factory(app.preferencesRepository))
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    LaunchedEffect(settings) {
        val current = settings ?: return@LaunchedEffect
        val destination = if (current.userName.isNullOrBlank()) Screen.Onboarding.route else Screen.Main.route
        navController.navigate(destination) {
            popUpTo(Screen.Splash.route) { inclusive = true }
        }
    }

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        CircularProgressIndicator()
    }
}
