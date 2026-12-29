package com.adawat.app.expenses

import java.time.LocalDate

enum class ExpenseCategory {
    FOOD,
    TRANSPORT,
    BILLS,
    SHOPPING,
    HEALTH,
    EDUCATION,
    FUN,
    OTHER,
}

data class Expense(
    val id: String,
    val title: String,
    val amount: Double,
    val category: ExpenseCategory,
    val dateEpochDay: Long,
    val note: String = "",
) {
    val date: LocalDate
        get() = LocalDate.ofEpochDay(dateEpochDay)
}

fun sumExpenses(expenses: List<Expense>): Double = expenses.sumOf { it.amount }
