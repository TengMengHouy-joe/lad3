package com.example.lab3.data

const val USD_TO_KHR_RATE = 4000.0

fun convertToKhr(amount: Double, currency: String): Double {
    return when (currency.uppercase()) {
        "USD" -> amount * USD_TO_KHR_RATE
        "KHR" -> amount
        else -> 0.0
    }
}
