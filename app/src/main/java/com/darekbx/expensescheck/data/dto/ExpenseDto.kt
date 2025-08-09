package com.darekbx.expensescheck.data.dto

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.darekbx.expensescheck.model.PdfEntry
import java.util.UUID

@Entity(tableName = "expense")
data class ExpenseDto(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val amount: String,
    val title: String,
    val description: String,
    val transactionDate: String,
    val statementId: String,
    val excludedFromStatement: Boolean = false
) {
    companion object {
        fun PdfEntry.toDto(statementId: String): ExpenseDto {
            return ExpenseDto(
                amount = amount,
                title = title,
                description = description,
                transactionDate = transactionDate,
                statementId = statementId
            )
        }
    }
}
