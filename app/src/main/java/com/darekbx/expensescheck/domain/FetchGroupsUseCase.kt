package com.darekbx.expensescheck.domain

import com.darekbx.expensescheck.data.dao.ExpensesDao
import com.darekbx.expensescheck.model.GroupEntry
import com.darekbx.expensescheck.model.GroupEntry.Companion.fromDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class FetchGroupsUseCase(private val expensesDao: ExpensesDao) {
    suspend operator fun invoke(): List<GroupEntry> = withContext(Dispatchers.IO) {
        expensesDao.getGroups().map { dto -> dto.fromDto() }
    }
}
