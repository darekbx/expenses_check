package com.darekbx.expensescheck.modules.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.darekbx.expensescheck.domain.AddGroupUseCase
import com.darekbx.expensescheck.domain.DeleteGroupUseCase
import com.darekbx.expensescheck.domain.FetchGroupsUseCase
import com.darekbx.expensescheck.model.GroupEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class GroupsUiState {
    data object Idle : GroupsUiState()
    data object Loading : GroupsUiState()
    data object AddDialog : GroupsUiState()
    data class Success(val groups: List<GroupEntry>) : GroupsUiState()
    data class Error(val exception: Exception) : GroupsUiState()
}

class GroupsViewModel(
    private val fetchGroupsUseCase: FetchGroupsUseCase,
    private val addGroupUseCase: AddGroupUseCase,
    private val deleteGroupUseCase: DeleteGroupUseCase
): ViewModel() {

    private val _uiState = MutableStateFlow<GroupsUiState>(GroupsUiState.Idle)
    val uiState: StateFlow<GroupsUiState> = _uiState.asStateFlow()

    fun fetchGroups() {
        viewModelScope.launch {
            _uiState.value = GroupsUiState.Loading
            try {
                val groups = fetchGroupsUseCase()
                _uiState.value = GroupsUiState.Success(groups)
            } catch (e: Exception) {
                _uiState.value = GroupsUiState.Error(e)
            }
        }
    }

    fun addGroup(name: String, color: Int) {
        viewModelScope.launch {
            _uiState.value = GroupsUiState.Loading
            try {
                addGroupUseCase(name, color)
                fetchGroups()
            } catch (e: Exception) {
                _uiState.value = GroupsUiState.Error(e)
            }
        }
    }

    fun deleteGroup(groupId: String) {
        viewModelScope.launch {
            _uiState.value = GroupsUiState.Loading
            try {
                deleteGroupUseCase(groupId)
                fetchGroups()
            } catch (e: Exception) {
                _uiState.value = GroupsUiState.Error(e)
            }
        }
    }

    fun showAddDialog() {
        _uiState.value = GroupsUiState.AddDialog
    }
}
