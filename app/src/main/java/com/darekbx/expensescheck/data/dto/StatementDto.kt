package com.darekbx.expensescheck.data.dto

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "statement")
data class StatementDto(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val date: String
)
