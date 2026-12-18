package com.example.hooligan

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.text.NumberFormat
import java.time.format.DateTimeFormatter
import java.util.Locale

const val USD_TO_KHR_RATE = 4000

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseDashboard(
    uiState: ExpenseUiState,
    categories: List<String>,
    onExpenseClick: (Expense) -> Unit,
    onAddExpense: () -> Unit,
    onDeleteExpense: (Expense) -> Unit,
    onRetry: () -> Unit,
    snackbarHostState: SnackbarHostState
) {
    var selectedCategory by rememberSaveable { mutableStateOf("All") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(text = stringResource(id = R.string.dashboard_title)) },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        },
        floatingActionButton = {
            if (uiState is ExpenseUiState.Success) {
                FloatingActionButton(
                    onClick = onAddExpense,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = stringResource(id = R.string.action_add)
                    )
                }
            }
        },
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) }
    ) { innerPadding ->
        when (uiState) {
            is ExpenseUiState.Loading -> {
                DashboardLoadingView(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            }

            is ExpenseUiState.Error -> {
                DashboardErrorView(
                    onRetry = onRetry,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                )
            }

            is ExpenseUiState.Success -> {
                val expenses = uiState.expenses
                val filteredExpenses = if (selectedCategory == "All") {
                    expenses
                } else {
                    expenses.filter { it.category == selectedCategory }
                }

                val totalKhr = filteredExpenses.sumOf { expense ->
                    if (expense.currency == "USD") {
                        expense.amount * USD_TO_KHR_RATE
                    } else {
                        expense.amount
                    }
                }

                val animatedTotalKhr by animateFloatAsState(
                    targetValue = totalKhr.toFloat(),
                    animationSpec = tween(durationMillis = 500),
                    label = "TotalCounterAnimation"
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = dimensionResource(id = R.dimen.spacing_medium)),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.spacing_medium))
                ) {
                    item {
                        Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.spacing_extra_small)))
                        MonthlyTotalCard(totalKhr = animatedTotalKhr)
                    }

                    item {
                        DashboardCategoryFilter(
                            categories = categories,
                            selectedCategory = selectedCategory,
                            onSelectCategory = { selectedCategory = it }
                        )
                    }

                    item {
                        CategorySpending(expenses = filteredExpenses)
                    }

                    item {
                        Text(
                            text = stringResource(id = R.string.recent_expenses_title),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    if (filteredExpenses.isEmpty()) {
                        item {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(dimensionResource(id = R.dimen.spacing_extra_large)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = stringResource(id = R.string.empty_expenses_message),
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.outline
                                )
                            }
                        }
                    } else {
                        items(
                            items = filteredExpenses,
                            key = { it.id }
                        ) { expense ->
                            ExpenseRow(
                                expense = expense,
                                onClick = { onExpenseClick(expense) },
                                onDelete = { onDeleteExpense(expense) }
                            )
                        }
                    }

                    item {
                        Spacer(modifier = Modifier.height(80.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun DashboardCategoryFilter(
    categories: List<String>,
    selectedCategory: String,
    onSelectCategory: (String) -> Unit
) {
    val scrollState = rememberScrollState()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .horizontalScroll(scrollState),
        horizontalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.spacing_small))
    ) {
        FilterChip(
            selected = selectedCategory == "All",
            onClick = { onSelectCategory("All") },
            label = { Text(stringResource(id = R.string.filter_all)) }
        )
        categories.forEach { category ->
            FilterChip(
                selected = selectedCategory == category,
                onClick = { onSelectCategory(category) },
                label = { Text(category) }
            )
        }
    }
}

@Composable
fun MonthlyTotalCard(totalKhr: Float) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(modifier = Modifier.padding(dimensionResource(id = R.dimen.spacing_large))) {
            Text(
                text = stringResource(id = R.string.monthly_total_title),
                style = MaterialTheme.typography.titleMedium
            )

            Spacer(modifier = Modifier.height(dimensionResource(id = R.dimen.spacing_small)))

            val formatted = NumberFormat.getNumberInstance(Locale.US).format(totalKhr.toLong())
            Text(
                text = "$formatted KHR",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun CategorySpending(expenses: List<Expense>) {
    val categoryTotals = expenses
        .groupBy { it.category }
        .mapValues { entry ->
            entry.value.sumOf { exp ->
                if (exp.currency == "USD") exp.amount * USD_TO_KHR_RATE else exp.amount
            }
        }

    val maxAmount = categoryTotals.values.maxOrNull() ?: 1.0

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp)
    ) {
        Column(
            modifier = Modifier.padding(dimensionResource(id = R.dimen.spacing_medium)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.spacing_small))
        ) {
            Text(
                text = stringResource(id = R.string.category_spending_title),
                style = MaterialTheme.typography.titleMedium
            )

            if (categoryTotals.isEmpty()) {
                Text(
                    text = stringResource(id = R.string.empty_expenses_message),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.outline
                )
            } else {
                categoryTotals.forEach { (category, amount) ->
                    Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.spacing_extra_small))) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = category,
                                style = MaterialTheme.typography.bodyMedium
                            )
                            val formatted = NumberFormat.getNumberInstance(Locale.US).format(amount.toLong())
                            Text(
                                text = "$formatted KHR",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(dimensionResource(id = R.dimen.bar_height))
                                .background(
                                    color = MaterialTheme.colorScheme.surfaceVariant,
                                    shape = MaterialTheme.shapes.small
                                )
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth((amount / maxAmount).toFloat().coerceIn(0f, 1f))
                                    .height(dimensionResource(id = R.dimen.bar_height))
                                    .background(
                                        color = MaterialTheme.colorScheme.primary,
                                        shape = MaterialTheme.shapes.small
                                    )
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ExpenseRow(
    expense: Expense,
    onClick: () -> Unit,
    onDelete: () -> Unit
) {
    val displayName = if (!expense.remark.isNullOrBlank()) expense.remark else expense.category

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(dimensionResource(id = R.dimen.spacing_medium)),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = displayName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )

                Spacer(modifier = Modifier.height(2.dp))

                Text(
                    text = if (!expense.remark.isNullOrBlank()) {
                        "${expense.category} • ${expense.date.format(DateTimeFormatter.ISO_LOCAL_DATE)}"
                    } else {
                        expense.date.format(DateTimeFormatter.ISO_LOCAL_DATE)
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline
                )
            }

            val amountDisplay = if (expense.currency == "KHR") {
                "${NumberFormat.getNumberInstance(Locale.US).format(expense.amount.toLong())} KHR"
            } else {
                "${expense.currency} ${String.format(Locale.US, "%.2f", expense.amount)}"
            }

            Text(
                text = amountDisplay,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.padding(horizontal = dimensionResource(id = R.dimen.spacing_small))
            )

            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = stringResource(id = R.string.action_delete),
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

// D10 Loading View: Spinner + animated skeleton placeholder rows
@Composable
fun DashboardLoadingView(modifier: Modifier = Modifier) {
    val infiniteTransition = rememberInfiniteTransition(label = "SkeletonPulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.35f,
        targetValue = 0.85f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 800),
            repeatMode = RepeatMode.Reverse
        ),
        label = "PulseAlpha"
    )
    val placeholderColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = pulseAlpha)

    Column(
        modifier = modifier.padding(dimensionResource(id = R.dimen.spacing_medium)),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(dimensionResource(id = R.dimen.spacing_medium))
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)

        Text(
            text = stringResource(id = R.string.loading_expenses),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(8.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(96.dp)
                .background(color = placeholderColor, shape = RoundedCornerShape(20.dp))
        )

        repeat(4) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(68.dp)
                    .background(color = placeholderColor, shape = RoundedCornerShape(16.dp))
            )
        }
    }
}

// D11 Error View: Full-screen error state with Retry button
@Composable
fun DashboardErrorView(
    onRetry: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier.padding(dimensionResource(id = R.dimen.spacing_extra_large)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.CloudOff,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.error,
                modifier = Modifier.size(64.dp)
            )

            Text(
                text = stringResource(id = R.string.error_load_title),
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )

            Text(
                text = stringResource(id = R.string.error_load_message),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onRetry,
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.action_retry),
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}