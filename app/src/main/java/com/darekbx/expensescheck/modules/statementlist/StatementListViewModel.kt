package com.darekbx.expensescheck.modules.statementlist

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.darekbx.expensescheck.BuildConfig
import com.darekbx.expensescheck.domain.FetchStatementsUseCase
import com.darekbx.expensescheck.model.StatementEntry
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class StatementListState {

    data class Success(val statements: List<StatementEntry>): StatementListState()
    data class Error(val exception: Exception) : StatementListState()
    object Loading : StatementListState()
    object Idle : StatementListState()
}


class StatementListViewModel(
    private val fetchStatementsUseCase: FetchStatementsUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<StatementListState>(StatementListState.Idle)
    val uiState: StateFlow<StatementListState> = _uiState.asStateFlow()

    fun fetchStatements() {
        viewModelScope.launch {
            _uiState.value = StatementListState.Loading
            try {
                delay(500) // Added delay for better UX
                val expenses = fetchStatementsUseCase()
                _uiState.value = StatementListState.Success(expenses)
            } catch (e: Exception) {
                if (BuildConfig.DEBUG) {
                    e.printStackTrace()
                }
                _uiState.value = StatementListState.Error(e)
            }
        }
    }

    fun resetState() {
        _uiState.value = StatementListState.Idle
    }
}