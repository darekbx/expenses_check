package com.darekbx.expensescheck.domain

import com.darekbx.expensescheck.data.dao.ExpensesDao
import com.darekbx.expensescheck.model.ExpenseEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class FetchExpensesUseCase(private val expensesDao: ExpensesDao) {

    suspend operator fun invoke(
        statementId: String,
        includeExcluded: Boolean = false
    ): List<ExpenseEntry> = withContext(Dispatchers.IO) {
        expensesDao
            .getExpenses(statementId)
            .filter { includeExcluded || !it.excludedFromStatement }
            .map { dto ->
                ExpenseEntry(
                    id = dto.id,
                    amount = dto.amount.toDouble(),
                    title = dto.title,
                    description = dto.description,
                    transactionDate = dto.transactionDate,
                    excluded = dto.excludedFromStatement
                )
            }
    }

    suspend operator fun invoke(
        includeExcluded: Boolean = false
    ): List<ExpenseEntry> = withContext(Dispatchers.IO) {
        expensesDao
            .getExpenses()
            .filter { includeExcluded || !it.excludedFromStatement }
            .map { dto ->
                ExpenseEntry(
                    id = dto.id,
                    amount = dto.amount.toDouble(),
                    title = dto.title,
                    description = dto.description,
                    transactionDate = dto.transactionDate,
                    excluded = dto.excludedFromStatement
                )
            }
    }
}
