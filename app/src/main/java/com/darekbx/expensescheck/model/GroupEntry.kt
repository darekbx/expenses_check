package com.darekbx.expensescheck.model

import com.darekbx.expensescheck.data.dto.GroupDto

data class GroupEntry(
    val id: String,
    val name: String,
    val color: Int
) {
    companion object {
        fun GroupDto.fromDto(): GroupEntry {
            return GroupEntry(
                id = id,
                name = name,
                color = color
            )
        }
    }
}
