package com.example.lab8.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.TrendingDown
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.lab8.FinanceApplication
import com.example.lab8.data.Currency
import com.example.lab8.model.FinanceItem
import com.example.lab8.ui.theme.AppTheme
import com.example.lab8.ui.theme.ExtendedTheme
import com.example.lab8.ui.theme.ThemePreviews
import com.example.lab8.viewmodel.DetailUiState
import com.example.lab8.viewmodel.DetailViewModel

// Task 3 — DetailScreen uses DetailViewModel with factory; handles Loading/Success/Error states
// onBack is a navigation callback — stays as View parameter (Task 5)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DetailScreen(itemId: Int, onBack: () -> Unit) {
    val app = LocalContext.current.applicationContext as FinanceApplication
    val viewModel: DetailViewModel =
        viewModel(factory = DetailViewModel.factory(itemId, app.repository, app.preferencesRepository))
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Деталі операції") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Назад")
                    }
                },
                actions = {
                    val state = uiState
                    if (state is DetailUiState.Success) {
                        IconButton(onClick = { viewModel.toggleFavorite() }) {
                            Icon(
                                imageVector = if (state.item.isFavorite) Icons.Filled.Star else Icons.Filled.StarBorder,
                                contentDescription = if (state.item.isFavorite) "Прибрати з обраних" else "Додати в обрані"
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        // Task 3 — when expression covers all sealed interface variants
        when (val state = uiState) {
            is DetailUiState.Loading -> {
                Box(
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is DetailUiState.Error -> {
                Column(
                    modifier = Modifier.fillMaxSize().padding(innerPadding).padding(32.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        "Помилка",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        state.message,
                        textAlign = TextAlign.Center,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(24.dp))
                    Button(onClick = onBack) { Text("Повернутись") }
                }
            }

            is DetailUiState.Success -> {
                DetailContent(
                    item = state.item,
                    relatedItems = state.relatedItems,
                    categoryTotal = state.categoryTotal,
                    currency = state.currency,
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }
    }
}

@Composable
private fun DetailContent(
    item: FinanceItem,
    relatedItems: List<FinanceItem>,
    categoryTotal: Double,
    currency: Currency,
    modifier: Modifier = Modifier
) {
    val accentColor = if (item.isExpense) ExtendedTheme.colors.expense else ExtendedTheme.colors.income
    val bgColor      = if (item.isExpense) ExtendedTheme.colors.expenseContainer else ExtendedTheme.colors.incomeContainer

    Column(
        modifier = modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier.size(100.dp).clip(CircleShape).background(bgColor),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = if (item.isExpense) Icons.Filled.TrendingDown else Icons.Filled.TrendingUp,
                contentDescription = null,
                tint = accentColor,
                modifier = Modifier.size(52.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))
        Text(
            if (item.isExpense) "Витрата" else "Дохід",
            style = MaterialTheme.typography.bodyMedium,
            color = accentColor
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(item.title, style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(8.dp))

        Card(colors = CardDefaults.cardColors(containerColor = bgColor), modifier = Modifier.fillMaxWidth()) {
            Text(
                text = if (item.isExpense) "- ${item.amount} ${currency.symbol}" else "+ ${item.amount} ${currency.symbol}",
                style = MaterialTheme.typography.headlineSmall,
                color = accentColor,
                modifier = Modifier.fillMaxWidth().padding(16.dp),
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Computed stat from ViewModel: total for same category
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = "Загалом по категорії «${if (item.isExpense) "Витрати" else "Доходи"}»:",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(text = "$categoryTotal ${currency.symbol}", style = MaterialTheme.typography.titleMedium)
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
        HorizontalDivider()
        Spacer(modifier = Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.Top) {
            Icon(Icons.Filled.CalendarToday, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text("Дата", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(item.date, style = MaterialTheme.typography.titleSmall)
            }
        }

        HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

        Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.Top) {
            Icon(Icons.Filled.Description, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Spacer(modifier = Modifier.width(12.dp))
            Column {
                Text("Опис", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(item.description, style = MaterialTheme.typography.titleSmall)
            }
        }

        // Related items — computed by ViewModel (Task 3)
        if (relatedItems.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                "Схожі операції",
                style = MaterialTheme.typography.titleSmall,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(relatedItems) { related ->
                    val relatedAccent = if (related.isExpense) ExtendedTheme.colors.expense else ExtendedTheme.colors.income
                    val relatedContainer = if (related.isExpense) ExtendedTheme.colors.expenseContainer else ExtendedTheme.colors.incomeContainer
                    val relatedOnContainer = if (related.isExpense) ExtendedTheme.colors.onExpenseContainer else ExtendedTheme.colors.onIncomeContainer

                    Card(colors = CardDefaults.cardColors(containerColor = relatedContainer)) {
                        Column(modifier = Modifier.padding(10.dp).width(120.dp)) {
                            Text(
                                related.title,
                                style = MaterialTheme.typography.labelMedium,
                                color = relatedOnContainer,
                                maxLines = 1
                            )
                            Text(
                                if (related.isExpense) "- ${related.amount} ${currency.symbol}" else "+ ${related.amount} ${currency.symbol}",
                                style = MaterialTheme.typography.labelMedium,
                                color = relatedAccent
                            )
                        }
                    }
                }
            }
        }
    }
}

@ThemePreviews
@Composable
fun DetailScreenPreview() {
    AppTheme { DetailScreen(itemId = 1, onBack = {}) }
}
