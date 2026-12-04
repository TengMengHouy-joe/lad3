package com.example.lab3

import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object DashboardRoute : NavKey

@Serializable
data class DetailRoute(
    val expenseId: String
) : NavKey

@Serializable
data class FormRoute(
    val expenseId: String? = null
) : NavKey