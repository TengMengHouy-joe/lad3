package com.example.lab3.network

import kotlinx.serialization.Serializable

@Serializable
data class ExpenseDto(
    val id: String,
    val amount: Double,
    val currency: String = "KHR",
    val category: String,
    val remark: String? = null,
    val createdDate: String
)
