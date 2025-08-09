package com.darekbx.expensescheck.modules.statistics

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.darekbx.expensescheck.BuildConfig
import com.darekbx.expensescheck.domain.FetchExpensesUseCase
import com.darekbx.expensescheck.model.ExpenseGroup
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlin.math.abs

sealed class StatisticsState {
    data class Success(val groups: List<ExpenseGroup>, val total: Double) : StatisticsState()
    data class Error(val exception: Exception) : StatisticsState()
    object Loading : StatisticsState()
    object Idle : StatisticsState()
}

class StatisticsViewModel(
    private val fetchExpensesUseCase: FetchExpensesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<StatisticsState>(StatisticsState.Idle)
    val uiState: StateFlow<StatisticsState> = _uiState.asStateFlow()

    fun fetchGroupExpenses(statementId: String? = null) {
        viewModelScope.launch {
            _uiState.value = StatisticsState.Loading
            try {
                val expenses = statementId
                    ?.let { fetchExpensesUseCase(it, includeExcluded = false) }
                    ?: fetchExpensesUseCase(includeExcluded = false)
                val outgoingExpenses = expenses.filter { it.amount < 0 }
                val totalOutgoingAmount = outgoingExpenses.sumOf { it.amount }
                val groupped = outgoingExpenses
                    .groupBy { it.description.removeNonAZ().take(MAX_LABEL_LENGTH) }
                    .map { (_, value) ->
                        val percentage = (abs(value.sumOf { it.amount }) / abs(totalOutgoingAmount)) * 100
                        ExpenseGroup(
                            label = value.first().description.removeNonAZ(),
                            total = value.sumOf { it.amount },
                            count = value.size,
                            percentage = percentage
                        )
                    }
                    .sortedBy { it.total }
                    .take(MAX_GROUPS)
                _uiState.value = StatisticsState.Success(groupped, totalOutgoingAmount)
            } catch (e: Exception) {
                if (BuildConfig.DEBUG) {
                    e.printStackTrace()
                }
                _uiState.value = StatisticsState.Error(e)
            }
        }
    }

    fun resetState() {
        _uiState.value = StatisticsState.Idle
    }

    private fun String.removeNonAZ(): String {
        return this
            .replace(Regex("[^a-zA-Z\\s]"), "")
            .replace(Regex("\\s+"), " ")
    }

    companion object {
        private const val MAX_GROUPS = 15
        private const val MAX_LABEL_LENGTH = 20
    }
}
