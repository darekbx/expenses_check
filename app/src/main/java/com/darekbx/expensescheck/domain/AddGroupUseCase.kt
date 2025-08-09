package com.darekbx.expensescheck.domain

import com.darekbx.expensescheck.data.dao.ExpensesDao
import com.darekbx.expensescheck.data.dto.GroupDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AddGroupUseCase(private val expensesDao: ExpensesDao) {
    suspend operator fun invoke(name: String, color: Int) {
        withContext(Dispatchers.IO) {
            val group = GroupDto(name = name, color = color)
            expensesDao.insertGroup(group)
        }
    }
}
