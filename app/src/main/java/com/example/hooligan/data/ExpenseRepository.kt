package com.example.hooligan.data

import com.example.hooligan.Expense

class ExpenseRepository(
    private val apiService: ExpenseApiService = ExpenseApi.service
) {
    suspend fun getExpenses(): List<Expense> {
        return apiService.getExpenses().map { it.toExpense() }
    }

    suspend fun addExpense(expense: Expense): Expense {
        return apiService.createExpense(expense.toDto()).toExpense()
    }

    suspend fun updateExpense(expense: Expense): Expense {
        return apiService.updateExpense(expense.id, expense.toDto()).toExpense()
    }

    suspend fun deleteExpense(id: String) {
        apiService.deleteExpense(id)
    }
}
