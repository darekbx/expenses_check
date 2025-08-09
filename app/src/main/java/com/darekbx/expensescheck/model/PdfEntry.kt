package com.darekbx.expensescheck.model

data class PdfEntry(
    val amount: String,
    val title: String,
    val description: String,
    val transactionDate: String
)
