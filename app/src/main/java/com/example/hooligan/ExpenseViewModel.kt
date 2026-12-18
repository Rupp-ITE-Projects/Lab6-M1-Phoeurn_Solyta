package com.example.hooligan

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.hooligan.data.ExpenseRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface ExpenseUiState {
    data object Loading : ExpenseUiState
    data class Success(val expenses: List<Expense>) : ExpenseUiState
    data class Error(val message: String) : ExpenseUiState
}

class ExpenseViewModel(
    private val repository: ExpenseRepository = ExpenseRepository()
) : ViewModel() {

    private val logTag = "ExpenseViewModel"

    private val _uiState = MutableStateFlow<ExpenseUiState>(ExpenseUiState.Loading)
    val uiState: StateFlow<ExpenseUiState> = _uiState.asStateFlow()

    init {
        loadExpenses()
    }

    fun loadExpenses() {
        viewModelScope.launch {
            _uiState.value = ExpenseUiState.Loading
            try {
                val expenses = repository.getExpenses()
                _uiState.value = ExpenseUiState.Success(expenses)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(logTag, "Failed to load expenses", e)
                _uiState.value = ExpenseUiState.Error(
                    e.localizedMessage ?: "Something went wrong"
                )
            }
        }
    }

    fun addExpense(
        expense: Expense,
        onComplete: (Boolean) -> Unit = {}
    ) {
        viewModelScope.launch {
            try {
                val created = repository.addExpense(expense)
                _uiState.update { state ->
                    if (state is ExpenseUiState.Success) {
                        state.copy(expenses = listOf(created) + state.expenses)
                    } else {
                        state
                    }
                }
                Log.d(logTag, "Expense added: ID=${created.id}")
                onComplete(true)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(logTag, "Failed to add expense", e)
                onComplete(false)
            }
        }
    }

    fun updateExpense(
        expense: Expense,
        onComplete: (Boolean) -> Unit = {}
    ) {
        viewModelScope.launch {
            try {
                val updated = repository.updateExpense(expense)
                _uiState.update { state ->
                    if (state is ExpenseUiState.Success) {
                        state.copy(
                            expenses = state.expenses.map {
                                if (it.id == updated.id) updated else it
                            }
                        )
                    } else {
                        state
                    }
                }
                Log.d(logTag, "Expense updated: ID=${updated.id}")
                onComplete(true)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(logTag, "Failed to update expense", e)
                onComplete(false)
            }
        }
    }

    fun deleteExpense(
        expense: Expense,
        onDeleted: (removedIndex: Int) -> Unit = {},
        onError: () -> Unit = {}
    ) {
        val currentExpenses = (_uiState.value as? ExpenseUiState.Success)?.expenses ?: return
        val removedIndex = currentExpenses.indexOfFirst { it.id == expense.id }
        if (removedIndex == -1) return

        viewModelScope.launch {
            try {
                repository.deleteExpense(expense.id)
                _uiState.update { state ->
                    if (state is ExpenseUiState.Success) {
                        state.copy(expenses = state.expenses.filterNot { it.id == expense.id })
                    } else {
                        state
                    }
                }
                Log.d(logTag, "Expense deleted: ID=${expense.id}")
                onDeleted(removedIndex)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(logTag, "Failed to delete expense", e)
                onError()
            }
        }
    }

    fun restoreExpense(
        expense: Expense,
        index: Int,
        onComplete: (Boolean) -> Unit = {}
    ) {
        viewModelScope.launch {
            try {
                val restored = repository.addExpense(expense)
                _uiState.update { state ->
                    if (state is ExpenseUiState.Success) {
                        val mutable = state.expenses.toMutableList()
                        val insertAt = index.coerceIn(0, mutable.size)
                        mutable.add(insertAt, restored)
                        state.copy(expenses = mutable)
                    } else {
                        state
                    }
                }
                Log.d(logTag, "Expense restored (Undo): ID=${restored.id}")
                onComplete(true)
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                Log.e(logTag, "Failed to restore expense", e)
                onComplete(false)
            }
        }
    }
}
