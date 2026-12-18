
package com.example.lab3.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Undo
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.lab3.R
import com.example.lab3.data.Expense
import com.example.lab3.data.convertToKhr
import com.example.lab3.ui.components.CategoryView
import com.example.lab3.ui.components.ExpenseRow
import com.example.lab3.ui.components.TotalDisplay
import com.example.lab3.ui.components.getCategoryDisplayName

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseDashboard(
    expenses: List<Expense>,
    onAddExpense: () -> Unit,
    onDeleteExpense: (Expense) -> Unit,
    onUndoDelete: () -> Unit,
    onClickExpense: (Expense) -> Unit = {},
    modifier: Modifier = Modifier,
    canUndo: Boolean = false,
    snackbarHostState: SnackbarHostState = remember {
        SnackbarHostState()
    },
    isLoading: Boolean = false,
    error: String? = null,
    onRetry: () -> Unit = {}
) {

    // Remember selected category during screen rotation.
    var selectedCategory by rememberSaveable {
        mutableStateOf("All")
    }

    val categories = listOf(
        "All",
        "Food",
        "Transport",
        "Shopping",
        "Bills",
        "Other"
    )

    // Filter expenses.
    val filteredExpenses = if (selectedCategory == "All") {
        expenses
    } else {
        expenses.filter {
            it.category.equals(selectedCategory, ignoreCase = true)
        }
    }

    // Calculate total in KHR.
    val totalKhr = filteredExpenses.sumOf { expense ->
        convertToKhr(expense.amount, expense.currency)
    }

    Scaffold(
        modifier = modifier,

        topBar = {
            TopAppBar(
                title = {
                    Text(stringResource(R.string.app_name))
                },
                actions = {
                    AnimatedVisibility(visible = canUndo) {
                        TextButton(onClick = onUndoDelete) {
                            Icon(
                                imageVector = Icons.Default.Undo,
                                contentDescription = "Undo"
                            )
                            Text("Undo")
                        }
                    }
                }
            )
        },

        snackbarHost = {
            SnackbarHost(hostState = snackbarHostState)
        },

        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onAddExpense,
                icon = {
                    Icon(
                        imageVector = Icons.Default.Add,
                        contentDescription = "Add expense"
                    )
                },
                text = {
                    Text("Add Expense")
                }
            )
        }

    ) { innerPadding ->

        when {

            // Loading state
            isLoading -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    CircularProgressIndicator()

                    Text(
                        text = "Loading expenses...",
                        modifier = Modifier.padding(top = 16.dp),
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            // API error state
            error != null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = "Unable to load expenses",
                        style = MaterialTheme.typography.titleLarge
                    )

                    Text(
                        text = error,
                        modifier = Modifier.padding(top = 8.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )

                    Button(
                        onClick = onRetry,
                        modifier = Modifier.padding(top = 16.dp)
                    ) {
                        Text("Retry")
                    }
                }
            }

            // Normal dashboard
            else -> {

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),

                    contentPadding = PaddingValues(
                        bottom = dimensionResource(R.dimen.padding_normal)
                    ),

                    verticalArrangement = Arrangement.spacedBy(
                        dimensionResource(R.dimen.padding_small)
                    )
                ) {

                    // Total expenses in KHR.
                    item {
                        TotalDisplay(
                            totalAmount = totalKhr,
                            modifier = Modifier.fillMaxWidth()
                        )
                    }

                    // Category filter.
                    item {
                        Column(
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "Filter by Category",
                                style = MaterialTheme.typography.titleMedium,
                                modifier = Modifier.padding(
                                    horizontal = dimensionResource(
                                        R.dimen.padding_normal
                                    )
                                )
                            )

                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .horizontalScroll(
                                        rememberScrollState()
                                    )
                                    .padding(
                                        horizontal = dimensionResource(
                                            R.dimen.padding_normal
                                        )
                                    ),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                categories.forEach { category ->
                                    FilterChip(
                                        selected = selectedCategory == category,
                                        onClick = {
                                            selectedCategory = category
                                        },
                                        label = {
                                            Text(
                                                if (category == "All") {
                                                    "All"
                                                } else {
                                                    getCategoryDisplayName(category)
                                                }
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Category breakdown.
                    item {
                        CategoryView(
                            expenses = filteredExpenses
                        )
                    }

                    // Expense list heading.
                    item {
                        Text(
                            text = "Recent Expenses",
                            style = MaterialTheme.typography.titleLarge,
                            modifier = Modifier.padding(
                                horizontal = dimensionResource(
                                    R.dimen.padding_normal
                                )
                            )
                        )
                    }

                    // Empty state or filtered expense list.
                    if (filteredExpenses.isEmpty()) {

                        item {
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(
                                        horizontal = dimensionResource(
                                            R.dimen.padding_normal
                                        )
                                    ),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.surfaceVariant
                                )
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(
                                            dimensionResource(
                                                R.dimen.padding_large
                                            )
                                        ),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = if (selectedCategory == "All") {
                                            "No expenses yet"
                                        } else {
                                            "No expenses in this category"
                                        },
                                        style = MaterialTheme.typography.titleMedium
                                    )

                                    Text(
                                        text = "Add an expense to see it here.",
                                        style = MaterialTheme.typography.bodyMedium
                                    )

                                    Button(onClick = onAddExpense) {
                                        Text("Add Expense")
                                    }
                                }
                            }
                        }

                    } else {

                        items(
                            items = filteredExpenses,
                            key = { expense -> expense.id }
                        ) { expense ->

                            ExpenseRow(
                                expense = expense,
                                onDeleteExpense = onDeleteExpense,
                                onClickExpense = onClickExpense
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DashboardScreen(
    expenses: List<Expense>,
    onAddExpense: () -> Unit,
    onDeleteExpense: (Expense) -> Unit,
    onUndoDelete: () -> Unit,
    onClickExpense: (Expense) -> Unit = {},
    modifier: Modifier = Modifier,
    canUndo: Boolean = false,
    snackbarHostState: SnackbarHostState = remember {
        SnackbarHostState()
    },
    isLoading: Boolean = false,
    error: String? = null,
    onRetry: () -> Unit = {}
) {
    ExpenseDashboard(
        expenses = expenses,
        onAddExpense = onAddExpense,
        onDeleteExpense = onDeleteExpense,
        onUndoDelete = onUndoDelete,
        onClickExpense = onClickExpense,
        modifier = modifier,
        canUndo = canUndo,
        snackbarHostState = snackbarHostState,
        isLoading = isLoading,
        error = error,
        onRetry = onRetry
    )
}
