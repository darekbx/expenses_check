package com.darekbx.expensescheck.model

data class ExpenseGroup(
    val label: String,
    val total: Double,
    val count: Int,
    val percentage: Double
)