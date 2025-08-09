package com.darekbx.expensescheck.data.dto

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.util.UUID

@Entity(tableName = "group")
data class GroupDto(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String,
    val color: Int
)
