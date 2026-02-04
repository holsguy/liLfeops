package com.hustlebook.app.data

data class MonthlySummary(
    val income: Double = 0.0,
    val expense: Double = 0.0
) {
    val profit: Double get() = income - expense
}
