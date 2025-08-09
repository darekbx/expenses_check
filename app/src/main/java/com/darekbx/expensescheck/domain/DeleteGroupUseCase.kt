package com.darekbx.expensescheck.domain

import com.darekbx.expensescheck.data.dao.ExpensesDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class DeleteGroupUseCase(private val expensesDao: ExpensesDao) {
    suspend operator fun invoke(groupId: String) {
        withContext(Dispatchers.IO) {
            expensesDao.deleteGroup(groupId)
        }
    }
}
