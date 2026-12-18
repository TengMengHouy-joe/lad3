package com.example.lab3.repository

import com.example.lab3.data.Expense
import com.example.lab3.network.ApiClient
import com.example.lab3.network.ExpenseDto
import java.time.OffsetDateTime
import java.time.ZoneOffset
import java.time.format.DateTimeFormatter

class ExpenseRepository {

    private val api = ApiClient.expenseApi

    private fun ExpenseDto.toExpense(): Expense =
        Expense(
            id = id,
            amount = amount,
            currency = currency,
            category = category,
            date = OffsetDateTime.parse(createdDate).toLocalDate(),
            remark = remark
        )

    private fun Expense.toDto(): ExpenseDto {
        val dateTime = date
            .atStartOfDay()
            .atOffset(ZoneOffset.UTC)
            .format(DateTimeFormatter.ofPattern("yyyy-MM-dd'T'HH:mm:ssXXX"))

        return ExpenseDto(
            id = id,
            amount = amount,
            currency = currency,
            category = category,
            remark = remark,
            createdDate = dateTime
        )
    }

    suspend fun getExpenses(): List<Expense> =
        api.getExpenses().map { it.toExpense() }

    suspend fun addExpense(expense: Expense): Expense =
        api.createExpense(expense.toDto()).toExpense()

    suspend fun updateExpense(expense: Expense): Expense =
        api.updateExpense(expense.id, expense.toDto()).toExpense()

    suspend fun deleteExpense(id: String) {
        api.deleteExpense(id)
    }

    suspend fun undoDelete(expense: Expense): Expense =
        api.createExpense(expense.toDto()).toExpense()
}