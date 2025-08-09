package com.darekbx.expensescheck.domain

import com.darekbx.expensescheck.data.dao.ExpensesDao
import com.darekbx.expensescheck.data.dto.ExpenseDto.Companion.toDto
import com.darekbx.expensescheck.data.dto.StatementDto
import com.darekbx.expensescheck.model.PdfEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.util.UUID

class SaveEntiesUseCase(private val expensesDao: ExpensesDao) {

    suspend operator fun invoke(entries: List<PdfEntry>) {
        withContext(Dispatchers.IO) {
            // 1. Take middle entry date
            val middleTransactionDate = entries.get(entries.size / 2).transactionDate
            // 2. Split date to get month and year
            val dateParts = middleTransactionDate.split('.')
            val date = "${dateParts[0]}.${dateParts[1]}"
            val statementId = UUID.randomUUID().toString()
            // 3. Save statement
            expensesDao.addStatement(StatementDto(id = statementId, date = date))
            // 4. Save all entries with added statementId
            expensesDao.addExpenses(entries.map { it.toDto(statementId) })
        }
    }
}
