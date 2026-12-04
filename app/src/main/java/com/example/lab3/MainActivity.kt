
package com.example.lab3

import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.lab3.data.Expense
import com.example.lab3.data.sampleExpenses
import com.example.lab3.ui.ExpenseDashboard
import com.example.lab3.ui.ExpenseDetailScreen
import com.example.lab3.ui.ExpenseFormScreen
import com.example.lab3.ui.theme.Lab3Theme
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
fun ExpenseTrackerApp(tag: String) {

    // Expense data
    val expenses = remember {
        mutableStateListOf<Expense>().apply {
            addAll(sampleExpenses)
        }
    }

    // Deleted expense information for Undo
    var recentlyDeletedExpense by remember {
        mutableStateOf<Expense?>(null)
    }

    var recentlyDeletedIndex by remember {
        mutableIntStateOf(-1)
    }

    // Snackbar
    val snackbarHostState = remember {
        SnackbarHostState()
    }

    val scope = rememberCoroutineScope()

    val snackbarMessage = stringResource(
        id = R.string.expense_deleted
    )

    val undoActionLabel = stringResource(
        id = R.string.undo
    )

    // Navigation 3 back stack
    val backStack = rememberNavBackStack(
        DashboardRoute
    )

    // Restore a deleted expense
    fun undoDelete() {
        recentlyDeletedExpense?.let { restored ->

            val indexToInsert =
                if (recentlyDeletedIndex in 0..expenses.size) {
                    recentlyDeletedIndex
                } else {
                    0
                }

            expenses.add(indexToInsert, restored)

            Log.d(
                tag,
                "Expense restored: id=${restored.id}"
            )

            recentlyDeletedExpense = null
            recentlyDeletedIndex = -1
        }
    }

    // Delete an expense and show Undo Snackbar
    fun deleteExpense(expense: Expense) {

        val index = expenses.indexOfFirst {
            it.id == expense.id
        }

        if (index == -1) return

        recentlyDeletedExpense = expense
        recentlyDeletedIndex = index

        expenses.removeAt(index)

        Log.d(
            tag,
            "Expense deleted: id=${expense.id}"
        )

        scope.launch {

            snackbarHostState.currentSnackbarData?.dismiss()

            val result = snackbarHostState.showSnackbar(
                message = snackbarMessage,
                actionLabel = undoActionLabel,
                duration = SnackbarDuration.Short
            )

            if (result == SnackbarResult.ActionPerformed) {
                undoDelete()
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
                    expenses = expenses,

                    onAddExpense = {
                        // Open an empty form
                        backStack.add(
                            FormRoute()
                        )
                    },

                    onClickExpense = { expense ->
                        // Open selected expense details
                        backStack.add(
                            DetailRoute(expense.id)
                        )
                    },

                    onDeleteExpense = { expense ->
                        deleteExpense(expense)
                    },

                    onUndoDelete = {
                        undoDelete()
                    },

                    canUndo = recentlyDeletedExpense != null,

                    snackbarHostState = snackbarHostState
                )
            }

            // DETAIL
            entry<DetailRoute> { route ->

                val selectedExpense = expenses.firstOrNull {
                    it.id == route.expenseId
                }

                ExpenseDetailScreen(
                    expense = selectedExpense,

                    onBack = {
                        if (backStack.size > 1) {
                            backStack.removeLastOrNull()
                        }
                    },

                    onEdit = { expense ->
                        // Open form with existing expense ID
                        backStack.add(
                            FormRoute(expense.id)
                        )
                    },

                    onDelete = { expense ->
                        deleteExpense(expense)

                        // Return to Dashboard
                        if (backStack.size > 1) {
                            backStack.removeLastOrNull()
                        }
                    }
                )
            }


// FORM
            entry<FormRoute> { route ->

                val existingExpense = route.expenseId?.let { id ->
                    expenses.firstOrNull { it.id == id }
                }

                ExpenseFormScreen(
                    initialExpense = existingExpense,

                    onBack = {
                        if (backStack.size > 1) {
                            backStack.removeLastOrNull()
                        }
                    },

                    onSave = { savedExpense ->

                        val existingIndex = expenses.indexOfFirst {
                            it.id == savedExpense.id
                        }

                        if (existingIndex >= 0) {
                            // Update existing expense
                            expenses[existingIndex] = savedExpense
                        } else {
                            // Add new expense
                            expenses.add(0, savedExpense)
                        }

                        // Return directly to Dashboard
                        while (backStack.size > 1) {
                            backStack.removeLastOrNull()
                        }
                    }
                )
            }

        }
    )
}
