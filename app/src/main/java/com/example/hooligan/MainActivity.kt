package com.example.hooligan

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.hooligan.ui.theme.HooliganTheme
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            HooliganTheme {
                val expenseViewModel: ExpenseViewModel = viewModel()
                val uiState by expenseViewModel.uiState.collectAsStateWithLifecycle()
                val currentExpenses = (uiState as? ExpenseUiState.Success)?.expenses.orEmpty()

                val coroutineScope = rememberCoroutineScope()
                val snackbarHostState = remember { SnackbarHostState() }

                val availableCategories = listOf(
                    getString(R.string.cat_food),
                    getString(R.string.cat_shopping),
                    getString(R.string.cat_drinks),
                    getString(R.string.cat_transport)
                )

                val backStack = rememberNavBackStack(NavKey.Dashboard)

                fun handleDelete(expenseToDelete: Expense, popBack: Boolean = false) {
                    expenseViewModel.deleteExpense(
                        expense = expenseToDelete,
                        onDeleted = { removedIndex ->
                            if (popBack && backStack.size > 1) {
                                backStack.removeLastOrNull()
                            }
                            coroutineScope.launch {
                                snackbarHostState.currentSnackbarData?.dismiss()
                                val result = snackbarHostState.showSnackbar(
                                    message = getString(R.string.msg_expense_deleted),
                                    actionLabel = getString(R.string.action_undo),
                                    duration = SnackbarDuration.Short
                                )
                                if (result == SnackbarResult.ActionPerformed) {
                                    expenseViewModel.restoreExpense(
                                        expense = expenseToDelete,
                                        index = removedIndex
                                    ) { restored ->
                                        if (!restored) {
                                            coroutineScope.launch {
                                                snackbarHostState.showSnackbar(
                                                    message = getString(R.string.msg_action_failed),
                                                    duration = SnackbarDuration.Short
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        },
                        onError = {
                            coroutineScope.launch {
                                snackbarHostState.showSnackbar(
                                    message = getString(R.string.msg_action_failed),
                                    duration = SnackbarDuration.Short
                                )
                            }
                        }
                    )
                }

                NavDisplay(
                    backStack = backStack,
                    onBack = {
                        if (backStack.size > 1) {
                            backStack.removeLastOrNull()
                        }
                    }
                ) { navKey ->
                    when (navKey) {
                        is NavKey.Dashboard -> {
                            ExpenseDashboard(
                                uiState = uiState,
                                categories = availableCategories,
                                onExpenseClick = { clickedExpense ->
                                    backStack.add(NavKey.Detail(clickedExpense.id))
                                },
                                onAddExpense = {
                                    backStack.add(NavKey.Form(null))
                                },
                                onDeleteExpense = { expenseToDelete ->
                                    handleDelete(expenseToDelete, popBack = false)
                                },
                                onRetry = {
                                    expenseViewModel.loadExpenses()
                                },
                                snackbarHostState = snackbarHostState
                            )
                        }

                        is NavKey.Detail -> {
                            ExpenseDetailScreen(
                                expenseId = navKey.expenseId,
                                expenses = currentExpenses,
                                onBack = {
                                    backStack.removeLastOrNull()
                                },
                                onEdit = { expenseToEdit ->
                                    backStack.add(NavKey.Form(expenseToEdit.id))
                                },
                                onDelete = { expenseToDelete ->
                                    handleDelete(expenseToDelete, popBack = true)
                                }
                            )
                        }

                        is NavKey.Form -> {
                            val isEdit = navKey.expenseId != null
                            ExpenseFormScreen(
                                expenseId = navKey.expenseId,
                                expenses = currentExpenses,
                                categories = availableCategories,
                                onBack = {
                                    backStack.removeLastOrNull()
                                },
                                onSave = { savedExpense ->
                                    val onSaveComplete: (Boolean) -> Unit = { success ->
                                        if (success) {
                                            while (backStack.size > 1 && (backStack.last() is NavKey.Form || backStack.last() is NavKey.Detail)) {
                                                backStack.removeLastOrNull()
                                            }
                                            coroutineScope.launch {
                                                snackbarHostState.showSnackbar(
                                                    message = getString(R.string.msg_expense_saved),
                                                    duration = SnackbarDuration.Short
                                                )
                                            }
                                        } else {
                                            coroutineScope.launch {
                                                snackbarHostState.showSnackbar(
                                                    message = getString(R.string.msg_action_failed),
                                                    duration = SnackbarDuration.Short
                                                )
                                            }
                                        }
                                    }

                                    if (isEdit) {
                                        expenseViewModel.updateExpense(savedExpense, onSaveComplete)
                                    } else {
                                        expenseViewModel.addExpense(savedExpense, onSaveComplete)
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
