
package com.example.lab3.data

import java.time.LocalDate

data class Expense(
    val id: String,
    val amount: Double,
    val currency: String = "KHR",
    val category: String,
    val date: LocalDate,
    val remark: String? = null
)

val sampleExpenses = listOf(
    Expense(
        id = "1",
        amount = 12.50,
        currency = "USD",
        category = "Food",
        date = LocalDate.now(),
        remark = "Lunch"
    ),
    Expense(
        id = "2",
        amount = 45.00,
        currency = "USD",
        category = "Transport",
        date = LocalDate.now().minusDays(1),
        remark = "Gas"
    ),
    Expense(
        id = "3",
        amount = 120.00,
        currency = "USD",
        category = "Shopping",
        date = LocalDate.now().minusDays(2),
        remark = "Clothes"
    ),
    Expense(
        id = "4",
        amount = 8.00,
        currency = "USD",
        category = "Food",
        date = LocalDate.now().minusDays(3),
        remark = "Coffee"
    ),
    Expense(
        id = "5",
        amount = 60.00,
        currency = "USD",
        category = "Bills",
        date = LocalDate.now().minusDays(4),
        remark = "Internet"
    )
)
