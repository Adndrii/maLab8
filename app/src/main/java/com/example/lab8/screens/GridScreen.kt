package com.example.lab8.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lab8.FinanceApplication
import com.example.lab8.data.Currency
import com.example.lab8.model.FinanceItem
import com.example.lab8.ui.theme.AppTheme
import com.example.lab8.ui.theme.ExtendedTheme
import com.example.lab8.ui.theme.ThemePreviews
import com.example.lab8.viewmodel.GridViewModel
import com.example.lab8.viewmodel.SortOption

// Task 4 — View subscribes to GridViewModel; SortOption enum lives in ViewModel (no UI imports there)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GridScreen(
    viewModel: GridViewModel,
    onItemClick: (Int) -> Unit
) {
    val isLoading   by viewModel.isLoading.collectAsStateWithLifecycle()
    val sortedItems by viewModel.sortedItems.collectAsStateWithLifecycle()
    val sortOption  by viewModel.sortOption.collectAsStateWithLifecycle()
    val currency    by viewModel.currency.collectAsStateWithLifecycle()

    // dropdownExpanded is pure UI state — remember allowed
    var dropdownExpanded by remember { mutableStateOf(false) }

    if (isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Плитка операцій", style = MaterialTheme.typography.titleLarge)

            ExposedDropdownMenuBox(
                expanded = dropdownExpanded,
                onExpandedChange = { dropdownExpanded = it }
            ) {
                OutlinedTextField(
                    value = sortOption.label,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Сортування", style = MaterialTheme.typography.labelSmall) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dropdownExpanded) },
                    modifier = Modifier.width(180.dp).menuAnchor(MenuAnchorType.PrimaryNotEditable),
                    textStyle = MaterialTheme.typography.bodyMedium
                )
                ExposedDropdownMenu(
                    expanded = dropdownExpanded,
                    onDismissRequest = { dropdownExpanded = false }
                ) {
                    SortOption.entries.forEach { option ->
                        DropdownMenuItem(
                            text = { Text(option.label) },
                            // User action → ViewModel method, not setState
                            onClick = {
                                viewModel.setSortOption(option)
                                dropdownExpanded = false
                            }
                        )
                    }
                }
            }
        }

        HorizontalDivider()

        LazyVerticalGrid(
            columns = GridCells.Fixed(2),
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(sortedItems, key = { it.id }) { item ->
                FinanceGridItem(
                    item = item,
                    currency = currency,
                    onClick = { onItemClick(item.id) },
                    onToggleFavorite = { viewModel.toggleFavorite(item) }
                )
            }
        }
    }
}

@Composable
fun FinanceGridItem(
    item: FinanceItem,
    currency: Currency,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    val accentColor = if (item.isExpense) ExtendedTheme.colors.expense else ExtendedTheme.colors.income
    val containerColor = if (item.isExpense) ExtendedTheme.colors.expenseContainer else ExtendedTheme.colors.incomeContainer
    val onContainerColor = if (item.isExpense) ExtendedTheme.colors.onExpenseContainer else ExtendedTheme.colors.onIncomeContainer

    Card(
        modifier = Modifier.fillMaxWidth().aspectRatio(1f).clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier.fillMaxSize().padding(12.dp),
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                Icon(
                    imageVector = if (item.isExpense) Icons.Filled.TrendingDown else Icons.Filled.TrendingUp,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(24.dp)
                )
                Column {
                    Text(
                        item.title,
                        style = MaterialTheme.typography.titleSmall,
                        color = onContainerColor,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        if (item.isExpense) "- ${item.amount} ${currency.symbol}" else "+ ${item.amount} ${currency.symbol}",
                        style = MaterialTheme.typography.titleSmall,
                        color = accentColor
                    )
                    Text(item.date, style = MaterialTheme.typography.labelSmall, color = onContainerColor)
                }
            }

            IconButton(onClick = onToggleFavorite, modifier = Modifier.align(Alignment.TopEnd)) {
                Icon(
                    imageVector = if (item.isFavorite) Icons.Filled.Star else Icons.Filled.StarBorder,
                    contentDescription = if (item.isFavorite) "Прибрати з обраних" else "Додати в обрані",
                    tint = accentColor
                )
            }
        }
    }
}

@ThemePreviews
@Composable
fun GridScreenPreview() {
    val app = LocalContext.current.applicationContext as FinanceApplication
    AppTheme {
        GridScreen(
            viewModel = viewModel(factory = GridViewModel.factory(app.repository, app.preferencesRepository)),
            onItemClick = {}
        )
    }
}
