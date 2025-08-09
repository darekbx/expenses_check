package com.darekbx.expensescheck.data.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.darekbx.expensescheck.data.dto.ExpenseDto
import com.darekbx.expensescheck.data.dto.GroupDto
import com.darekbx.expensescheck.data.dto.StatementDto

@Dao
interface ExpensesDao {

    // Expenses
    @Insert
    suspend fun addExpenses(expenses: List<ExpenseDto>)

    @Query("SELECT * FROM expense WHERE statementId = :statementId")
    suspend fun getExpenses(statementId: String): List<ExpenseDto>

    @Query("SELECT * FROM expense")
    suspend fun getExpenses(): List<ExpenseDto>

    @Query("UPDATE expense SET excludedFromStatement = :excluded WHERE id = :expenseId")
    suspend fun setExpenseExcludedFromStatement(expenseId: String, excluded: Boolean)

    // Statements
    @Insert
    suspend fun addStatement(statement: StatementDto)

    @Query("SELECT * FROM statement")
    suspend fun getStatements(): List<StatementDto>

    // Groups
    @Insert
    suspend fun insertGroup(group: GroupDto)

    @Query("SELECT * FROM `group`")
    suspend fun getGroups(): List<GroupDto>

    @Query("DELETE FROM `group` WHERE id = :groupId")
    suspend fun deleteGroup(groupId: String)
}
