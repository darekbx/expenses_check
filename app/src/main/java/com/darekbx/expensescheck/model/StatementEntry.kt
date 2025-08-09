package com.darekbx.expensescheck.model

data class StatementEntry(
    val id: String,
    val date: String,
    val incomingAmount: Double,
    val outgoingAmount: Double,
    val expensesCount: Int,
)
