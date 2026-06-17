package com.example.lab8.screens

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.lab8.FinanceApplication
import com.example.lab8.navigation.NestedScreen
import com.example.lab8.navigation.TabScreen
import com.example.lab8.ui.theme.AppTheme
import com.example.lab8.ui.theme.ThemePreviews
import com.example.lab8.viewmodel.GridViewModel
import com.example.lab8.viewmodel.ListViewModel
import com.example.lab8.viewmodel.PreferencesViewModel

private data class TabItem(
    val screen: TabScreen,
    val label: String,
    val icon: ImageVector
)

private val tabItems = listOf(
    TabItem(TabScreen.List,    "Список",  Icons.Filled.List),
    TabItem(TabScreen.Grid,    "Плитка",  Icons.Filled.GridView),
    TabItem(TabScreen.Profile, "Профіль", Icons.Filled.Person)
)

// Task 5 — navigation structure unchanged from Lab5
// ViewModels are created here so they survive tab switches
@Composable
fun MainScreen() {
    val app = LocalContext.current.applicationContext as FinanceApplication

    // ViewModels scoped to this NavBackStackEntry — persist across tab switches
    val listViewModel: ListViewModel =
        viewModel(factory = ListViewModel.factory(app.repository, app.preferencesRepository))
    val gridViewModel: GridViewModel =
        viewModel(factory = GridViewModel.factory(app.repository, app.preferencesRepository))
    val preferencesViewModel: PreferencesViewModel =
        viewModel(factory = PreferencesViewModel.factory(app.preferencesRepository))

    // selectedTab is pure UI state — remember is allowed (Task 4)
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        bottomBar = {
            NavigationBar {
                tabItems.forEachIndexed { index, tab ->
                    NavigationBarItem(
                        selected = selectedTab == index,
                        onClick = { selectedTab = index },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        when (selectedTab) {
            0 -> ListTabHost(viewModel = listViewModel, modifier = Modifier.padding(innerPadding))
            1 -> GridTabHost(viewModel = gridViewModel, modifier = Modifier.padding(innerPadding))
            2 -> ProfileScreen(viewModel = preferencesViewModel, modifier = Modifier.padding(innerPadding))
        }
    }
}

@Composable
fun ListTabHost(viewModel: ListViewModel, modifier: Modifier = Modifier) {
    val listNavController = rememberNavController()

    NavHost(
        navController = listNavController,
        startDestination = "list_root",
        modifier = modifier.fillMaxSize()
    ) {
        composable("list_root") {
            ListScreen(
                viewModel = viewModel,
                onItemClick = { itemId ->
                    listNavController.navigate(NestedScreen.Detail.createRoute(itemId))
                }
            )
        }
        composable(
            route = NestedScreen.Detail.route,
            arguments = listOf(navArgument("itemId") { type = NavType.IntType })
        ) { backStackEntry ->
            val itemId = backStackEntry.arguments?.getInt("itemId") ?: 0
            DetailScreen(itemId = itemId, onBack = { listNavController.popBackStack() })
        }
    }
}

@Composable
fun GridTabHost(viewModel: GridViewModel, modifier: Modifier = Modifier) {
    val gridNavController = rememberNavController()

    NavHost(
        navController = gridNavController,
        startDestination = "grid_root",
        modifier = modifier.fillMaxSize()
    ) {
        composable("grid_root") {
            GridScreen(
                viewModel = viewModel,
                onItemClick = { itemId ->
                    gridNavController.navigate(NestedScreen.Detail.createRoute(itemId))
                }
            )
        }
        composable(
            route = NestedScreen.Detail.route,
            arguments = listOf(navArgument("itemId") { type = NavType.IntType })
        ) { backStackEntry ->
            val itemId = backStackEntry.arguments?.getInt("itemId") ?: 0
            DetailScreen(itemId = itemId, onBack = { gridNavController.popBackStack() })
        }
    }
}

@ThemePreviews
@Composable
fun MainScreenPreview() {
    AppTheme { MainScreen() }
}
