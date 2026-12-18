
package com.example.lab3.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lab3.data.Expense
import com.example.lab3.repository.ExpenseRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class ExpenseUiState(
    val expenses: List<Expense> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val recentlyDeleted: Boolean = false
)

private data class DeletedExpense(
    val expense: Expense,
    val index: Int
)

class ExpenseViewModel(
    private val repository: ExpenseRepository = ExpenseRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExpenseUiState())
    val uiState = _uiState.asStateFlow()

    private var deletedExpense: DeletedExpense? = null

    // Keeps DELETE and Undo POST in the correct order.
    private val deleteMutex = Mutex()

    init {
        loadExpenses()
    }

    // GET: Load expenses from API
    fun loadExpenses() {
        viewModelScope.launch {
            _uiState.update {
                it.copy(isLoading = true, error = null)
            }

            try {
                val expenses = repository.getExpenses()

                _uiState.update {
                    it.copy(
                        expenses = expenses,
                        isLoading = false,
                        error = null
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        error = e.message ?: "Unable to load expenses."
                    )
                }
            }
        }
    }

    // Retry GET request
    fun retry() {
        loadExpenses()
    }

    // POST: Add expense
    fun addExpense(expense: Expense) {
        viewModelScope.launch {
            // Update UI immediately
            _uiState.update {
                it.copy(
                    expenses = listOf(expense) + it.expenses,
                    error = null
                )
            }

            try {
                val savedExpense = repository.addExpense(expense)

                _uiState.update { state ->
                    state.copy(
                        expenses = state.expenses.map {
                            if (it.id == expense.id) savedExpense else it
                        },
                        error = null
                    )
                }
            } catch (e: Exception) {
                // Remove the temporary item if POST fails
                _uiState.update { state ->
                    state.copy(
                        expenses = state.expenses.filterNot {
                            it.id == expense.id
                        },
                        error = e.message ?: "Unable to add expense."
                    )
                }
            }
        }
    }

    // PUT: Update expense
    fun updateExpense(expense: Expense) {
        viewModelScope.launch {
            val previousExpense =
                _uiState.value.expenses.find {
                    it.id == expense.id
                } ?: return@launch

            // Update UI immediately
            _uiState.update { state ->
                state.copy(
                    expenses = state.expenses.map {
                        if (it.id == expense.id) expense else it
                    },
                    error = null
                )
            }

            try {
                val updatedExpense = repository.updateExpense(expense)

                _uiState.update { state ->
                    state.copy(
                        expenses = state.expenses.map {
                            if (it.id == expense.id) updatedExpense else it
                        },
                        error = null
                    )
                }
            } catch (e: Exception) {
                // Restore previous version if PUT fails
                _uiState.update { state ->
                    state.copy(
                        expenses = state.expenses.map {
                            if (it.id == expense.id) previousExpense else it
                        },
                        error = e.message ?: "Unable to update expense."
                    )
                }
            }
        }
    }

    // DELETE: Remove expense
    fun deleteExpense(expense: Expense) {
        val currentExpenses = _uiState.value.expenses

        val index = currentExpenses.indexOfFirst {
            it.id == expense.id
        }

        if (index == -1) return

        deletedExpense = DeletedExpense(expense, index)

        // Remove immediately from UI
        _uiState.update { state ->
            state.copy(
                expenses = state.expenses.filterNot {
                    it.id == expense.id
                },
                recentlyDeleted = true,
                error = null
            )
        }

        viewModelScope.launch {
            deleteMutex.withLock {
                try {
                    repository.deleteExpense(expense.id)
                } catch (e: Exception) {
                    // Restore expense if DELETE fails
                    _uiState.update { state ->
                        if (state.expenses.any {
                                it.id == expense.id
                            }) {
                            state.copy(
                                recentlyDeleted = false,
                                error = e.message
                                    ?: "Unable to delete expense."
                            )
                        } else {
                            state.copy(
                                expenses = state.expenses.toMutableList().apply {
                                    add(
                                        index.coerceIn(0, size),
                                        expense
                                    )
                                },
                                recentlyDeleted = false,
                                error = e.message
                                    ?: "Unable to delete expense."
                            )
                        }
                    }

                    if (deletedExpense?.expense?.id == expense.id) {
                        deletedExpense = null
                    }
                }
            }
        }
    }

    // Undo DELETE: POST the deleted expense again
    fun undoDelete() {
        val deleted = deletedExpense ?: return

        deletedExpense = null

        _uiState.update {
            it.copy(recentlyDeleted = false)
        }

        viewModelScope.launch {
            deleteMutex.withLock {
                // If DELETE failed, item may already be restored
                if (_uiState.value.expenses.any {
                        it.id == deleted.expense.id
                    }) {
                    return@withLock
                }

                try {
                    val restoredExpense =
                        repository.undoDelete(deleted.expense)

                    _uiState.update { state ->
                        state.copy(
                            expenses = state.expenses.toMutableList().apply {
                                add(
                                    deleted.index.coerceIn(0, size),
                                    restoredExpense
                                )
                            },
                            error = null
                        )
                    }
                } catch (e: Exception) {
                    deletedExpense = deleted

                    _uiState.update {
                        it.copy(
                            recentlyDeleted = true,
                            error = e.message
                                ?: "Unable to undo deletion."
                        )
                    }
                }
            }
        }
    }

    // Clear Undo state when Snackbar expires
    fun clearUndoState() {
        deletedExpense = null

        _uiState.update {
            it.copy(recentlyDeleted = false)
        }
    }
}
