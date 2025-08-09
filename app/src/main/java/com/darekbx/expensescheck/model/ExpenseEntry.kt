package com.darekbx.expensescheck.model

data class ExpenseEntry(
    val id: String,
    val amount: Double,
    val title: String,
    val description: String,
    val transactionDate: String,
    val excluded: Boolean,
)
