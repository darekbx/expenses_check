package com.darekbx.expensescheck.modules.statementedit

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.darekbx.expensescheck.BuildConfig
import com.darekbx.expensescheck.domain.FetchExpensesUseCase
import com.darekbx.expensescheck.domain.UpdateExcludedExpenseUseCase
import com.darekbx.expensescheck.model.ExpenseEntry
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class StatementEditState {

    data class Success(val statements: List<ExpenseEntry>): StatementEditState()
    data class Error(val exception: Exception) : StatementEditState()
    object Loading : StatementEditState()
    object Idle : StatementEditState()
}

class StatementEditViewModel(
    private val fetchExpensesUseCase: FetchExpensesUseCase,
    private val updateExcludedExpenseUseCase: UpdateExcludedExpenseUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<StatementEditState>(StatementEditState.Idle)
    val uiState: StateFlow<StatementEditState> = _uiState.asStateFlow()

    fun fetchExpenses(statementId: String) {
        viewModelScope.launch {
            _uiState.value = StatementEditState.Loading
            try {
                delay(500) // Added delay for better UX
                val expenses = fetchExpensesUseCase(statementId, includeExcluded = true)
                _uiState.value = StatementEditState.Success(expenses)
            } catch (e: Exception) {
                if (BuildConfig.DEBUG) {
                    e.printStackTrace()
                }
                _uiState.value = StatementEditState.Error(e)
            }
        }
    }

    fun updateExcludedExpense(expense: ExpenseEntry, excluded: Boolean) {
        viewModelScope.launch {
            updateExcludedExpenseUseCase(expense.id, excluded)
        }
    }

    fun resetState() {
        _uiState.value = StatementEditState.Idle
    }
}
