package com.darekbx.expensescheck.domain

import com.darekbx.expensescheck.data.dao.ExpensesDao
import com.darekbx.expensescheck.model.StatementEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.abs

class FetchStatementsUseCase(private val expensesDao: ExpensesDao) {

    suspend operator fun invoke(): List<StatementEntry> = withContext(Dispatchers.IO) {
        expensesDao
            .getStatements()
            .map { dto ->
                val expenses = expensesDao
                    .getExpenses(dto.id)
                    .filter { !it.excludedFromStatement }
                    .map { it.amount.toDouble() }
                StatementEntry(
                    id = dto.id,
                    date = dto.date,
                    incomingAmount = abs(expenses.filter { it > 0 }.sum()),
                    outgoingAmount = abs(expenses.filter { it < 0 }.sum()),
                    expensesCount = expenses.size
                )
            }
    }
}
