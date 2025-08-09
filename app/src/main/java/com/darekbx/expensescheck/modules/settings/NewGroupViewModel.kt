package com.darekbx.expensescheck.modules.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.darekbx.expensescheck.domain.FetchExpensesUseCase
import kotlinx.coroutines.launch

class NewGroupViewModel(private val fetchExpensesUseCase: FetchExpensesUseCase): ViewModel() {

    fun fetchExpenses(filter: String): List<String> {
        viewModelScope.launch {
            val expenses = fetchExpensesUseCase(filter)
            val filteredExpenses = expenses.filter {
                it.title.contains(filter, ignoreCase = true)
                        || it.description.contains(filter, ignoreCase = true)
            }

        }

        return emptyList()
    }
}