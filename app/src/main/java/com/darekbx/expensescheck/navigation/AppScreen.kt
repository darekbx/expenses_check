package com.darekbx.expensescheck.navigation

sealed class AppScreen {
    data object StatementList : AppScreen()
    data object NewStatement : AppScreen()
    data object Settings : AppScreen()
    data object SettingsGroups : AppScreen()
    data class Statistics(val id: String? = null) : AppScreen()
    data class StatementEdit(val id: String, val date: String) : AppScreen()
}
