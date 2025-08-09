package com.darekbx.expensescheck.domain

import com.darekbx.expensescheck.data.dao.ExpensesDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class UpdateExcludedExpenseUseCase(
    private val expensesDao: ExpensesDao
) {
    suspend operator fun invoke(
        expenseId: String,
        excluded: Boolean
    ) {
        withContext(Dispatchers.IO) {
            expensesDao.setExpenseExcludedFromStatement(
                expenseId = expenseId,
                excluded = excluded
            )
        }
    }
}
