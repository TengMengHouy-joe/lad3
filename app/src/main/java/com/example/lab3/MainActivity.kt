
package com.example.lab3

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.lab3.ui.ExpenseDashboard
import com.example.lab3.ui.ExpenseDetailScreen
import com.example.lab3.ui.ExpenseFormScreen
import com.example.lab3.ui.theme.Lab3Theme
import com.example.lab3.viewmodel.ExpenseViewModel
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val TAG = "ExpenseTrackerApp"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        Log.d(TAG, "onCreate called")

        setContent {
            Lab3Theme {
                ExpenseTrackerApp(tag = TAG)
            }
        }
    }

    override fun onStart() {
        super.onStart()
        Log.d(TAG, "onStart called")
    }

    override fun onResume() {
        super.onResume()
        Log.d(TAG, "onResume called")
    }

    override fun onPause() {
        super.onPause()
        Log.d(TAG, "onPause called")
    }

    override fun onStop() {
        super.onStop()
        Log.d(TAG, "onStop called")
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "onDestroy called")
    }
}

@Composable
fun ExpenseTrackerApp(
    tag: String,
    expenseViewModel: ExpenseViewModel = viewModel()
) {
    val uiState by expenseViewModel.uiState.collectAsStateWithLifecycle()

    val snackbarHostState = remember {
        SnackbarHostState()
    }

    val scope = rememberCoroutineScope()

    val backStack = rememberNavBackStack(
        DashboardRoute
    )

    // Show Undo snackbar after an expense is deleted.
    LaunchedEffect(uiState.recentlyDeleted) {
        if (uiState.recentlyDeleted) {
            snackbarHostState.currentSnackbarData?.dismiss()

            val result = snackbarHostState.showSnackbar(
                message = "Expense deleted",
                actionLabel = "Undo",
                duration = SnackbarDuration.Short
            )

            if (result == SnackbarResult.ActionPerformed) {
                expenseViewModel.undoDelete()
            } else {
                expenseViewModel.clearUndoState()
            }
        }
    }

    NavDisplay(
        backStack = backStack,

        onBack = {
            if (backStack.size > 1) {
                backStack.removeLastOrNull()
            }
        },

        entryProvider = entryProvider {

            // DASHBOARD
            entry<DashboardRoute> {

                ExpenseDashboard(
                    expenses = uiState.expenses,

                    onAddExpense = {
                        backStack.add(FormRoute())
                    },

                    onClickExpense = { expense ->
                        backStack.add(
                            DetailRoute(expense.id)
                        )
                    },

                    onDeleteExpense = { expense ->
                        expenseViewModel.deleteExpense(expense)
                    },

                    onUndoDelete = {
                        expenseViewModel.undoDelete()
                    },

                    canUndo = uiState.recentlyDeleted,

                    snackbarHostState = snackbarHostState,

                    isLoading = uiState.isLoading,

                    error = uiState.error,

                    onRetry = {
                        expenseViewModel.retry()
                    }
                )
            }

            // DETAIL
            entry<DetailRoute> { route ->

                val selectedExpense = uiState.expenses
                    .firstOrNull { it.id == route.expenseId }

                ExpenseDetailScreen(
                    expense = selectedExpense,

                    onBack = {
                        if (backStack.size > 1) {
                            backStack.removeLastOrNull()
                        }
                    },

                    onEdit = { expense ->
                        backStack.add(
                            FormRoute(expense.id)
                        )
                    },

                    onDelete = { expense ->
                        expenseViewModel.deleteExpense(expense)

                        if (backStack.size > 1) {
                            backStack.removeLastOrNull()
                        }
                    }
                )
            }

            // FORM
            entry<FormRoute> { route ->

                val existingExpense = route.expenseId?.let { id ->
                    uiState.expenses.firstOrNull {
                        it.id == id
                    }
                }

                ExpenseFormScreen(
                    initialExpense = existingExpense,

                    onBack = {
                        if (backStack.size > 1) {
                            backStack.removeLastOrNull()
                        }
                    },

                    onSave = { savedExpense ->

                        if (route.expenseId != null) {
                            expenseViewModel.updateExpense(savedExpense)
                        } else {
                            expenseViewModel.addExpense(savedExpense)
                        }

                        // Return to Dashboard.
                        while (backStack.size > 1) {
                            backStack.removeLastOrNull()
                        }
                    }
                )
            }
        }
    )
}
