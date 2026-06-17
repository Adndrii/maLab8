package com.example.lab8.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lab8.FinanceApplication
import com.example.lab8.data.Currency
import com.example.lab8.model.FinanceItem
import com.example.lab8.ui.theme.AppTheme
import com.example.lab8.ui.theme.ExtendedTheme
import com.example.lab8.ui.theme.ThemePreviews
import com.example.lab8.viewmodel.ListViewModel

// Task 2 — View subscribes to ViewModel state via collectAsStateWithLifecycle
// Navigation callbacks remain as View parameters (Task 5)
@Composable
fun ListScreen(
    viewModel: ListViewModel,
    onItemClick: (Int) -> Unit
) {
    val isLoading     by viewModel.isLoading.collectAsStateWithLifecycle()
    val filteredItems by viewModel.filteredItems.collectAsStateWithLifecycle()
    val filterState   by viewModel.filterState.collectAsStateWithLifecycle()
    val currency      by viewModel.currency.collectAsStateWithLifecycle()

    // showAddDialog is pure UI state — remember is allowed
    var showAddDialog by remember { mutableStateOf(false) }

    if (isLoading) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator()
        }
        return
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Filled.Add, contentDescription = "Додати операцію")
            }
        }
    ) { innerPadding ->
        Column(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
            Column(modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)) {
                Text("Фінансові операції", style = MaterialTheme.typography.titleLarge)
                Spacer(modifier = Modifier.height(8.dp))

                // Filter chips — user action passed to ViewModel method (not setState in View)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    viewModel.filterCategories.forEach { category ->
                        FilterChip(
                            selected = filterState == category,
                            onClick = { viewModel.setFilter(category) },
                            label = { Text(category) }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    "Відображено: ${filteredItems.size} операцій",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            HorizontalDivider()

            if (filteredItems.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        "Операцій не знайдено",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(filteredItems, key = { it.id }) { item ->
                        FinanceListItem(
                            item = item,
                            currency = currency,
                            onClick = { onItemClick(item.id) },
                            onToggleFavorite = { viewModel.toggleFavorite(item) },
                            onDelete = { viewModel.deleteItem(item) }
                        )
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddItemDialog(
            onConfirm = { title, amount, isExpense ->
                viewModel.addItem(title, amount, isExpense)
                showAddDialog = false
            },
            onDismiss = { showAddDialog = false }
        )
    }
}

@Composable
fun FinanceListItem(
    item: FinanceItem,
    currency: Currency,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDelete: () -> Unit
) {
    val accentColor = if (item.isExpense) ExtendedTheme.colors.expense else ExtendedTheme.colors.income
    val containerColor = if (item.isExpense) ExtendedTheme.colors.expenseContainer else ExtendedTheme.colors.incomeContainer
    val onContainerColor = if (item.isExpense) ExtendedTheme.colors.onExpenseContainer else ExtendedTheme.colors.onIncomeContainer

    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (item.isExpense) Icons.Filled.TrendingDown else Icons.Filled.TrendingUp,
                    contentDescription = null,
                    tint = accentColor,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(item.title, style = MaterialTheme.typography.titleSmall, color = onContainerColor)
                    Text(item.date, style = MaterialTheme.typography.bodySmall, color = onContainerColor)
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = if (item.isExpense) "- ${item.amount} ${currency.symbol}" else "+ ${item.amount} ${currency.symbol}",
                    style = MaterialTheme.typography.titleSmall,
                    color = accentColor
                )
                IconButton(onClick = onToggleFavorite) {
                    Icon(
                        imageVector = if (item.isFavorite) Icons.Filled.Star else Icons.Filled.StarBorder,
                        contentDescription = if (item.isFavorite) "Прибрати з обраних" else "Додати в обрані",
                        tint = accentColor
                    )
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Filled.Delete, contentDescription = "Видалити", tint = onContainerColor)
                }
            }
        }
    }
}

@Composable
private fun AddItemDialog(
    onConfirm: (title: String, amount: Double, isExpense: Boolean) -> Unit,
    onDismiss: () -> Unit
) {
    var title by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var isExpense by remember { mutableStateOf(true) }
    val amount = amountText.toDoubleOrNull()

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Нова операція") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Назва") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Сума") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = isExpense, onClick = { isExpense = true }, label = { Text("Витрата") })
                    FilterChip(selected = !isExpense, onClick = { isExpense = false }, label = { Text("Дохід") })
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = { if (title.isNotBlank() && amount != null) onConfirm(title, amount, isExpense) },
                enabled = title.isNotBlank() && amount != null
            ) {
                Text("Додати")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Скасувати") }
        }
    )
}

@ThemePreviews
@Composable
fun ListScreenPreview() {
    val app = LocalContext.current.applicationContext as FinanceApplication
    AppTheme {
        ListScreen(
            viewModel = viewModel(factory = ListViewModel.factory(app.repository, app.preferencesRepository)),
            onItemClick = {}
        )
    }
}
