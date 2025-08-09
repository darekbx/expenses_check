package com.darekbx.expensescheck.modules.settings.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.darekbx.expensescheck.model.GroupEntry
import com.darekbx.expensescheck.modules.ErrorDialog
import com.darekbx.expensescheck.modules.LoadingBox
import com.darekbx.expensescheck.modules.settings.GroupsUiState
import com.darekbx.expensescheck.modules.settings.GroupsViewModel
import com.darekbx.expensescheck.modules.theme.GREEN
import com.darekbx.expensescheck.modules.theme.RED
import com.darekbx.expensescheck.modules.theme.YELLOW
import org.koin.androidx.compose.koinViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Groups(viewModel: GroupsViewModel = koinViewModel()) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchGroups()
    }

    Scaffold(
        topBar = {
            TopAppBar(title = {
                Text(
                    text = "Groups",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.titleLarge
                )
            })
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { viewModel.showAddDialog() },
                content = { Icon(Icons.Default.Add, contentDescription = "Add Expense") }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .padding(innerPadding)
        ) {
            when (val state = uiState) {
                GroupsUiState.AddDialog -> {
                    NewGroupDialog(
                        onDismiss = viewModel::fetchGroups,
                        onSave = viewModel::addGroup
                    )
                }

                is GroupsUiState.Success -> {
                    GroupsList(state.groups) {
                        viewModel.deleteGroup(it.id)
                    }
                }

                is GroupsUiState.Error -> {
                    ErrorDialog(state.exception) {
                        viewModel.fetchGroups()
                    }
                }

                GroupsUiState.Loading -> LoadingBox()
                GroupsUiState.Idle -> {}
            }
        }
    }
}

@Composable
fun GroupsList(
    groups: List<GroupEntry>,
    onGroupClick: (GroupEntry) -> Unit = { },
    onGroupLongClick: (GroupEntry) -> Unit = { }
) {
    LazyColumn(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        items(groups) { group ->
            GroupListItem(group, onGroupClick, onGroupLongClick)
        }
    }
}

@Composable
private fun GroupListItem(
    group: GroupEntry,
    onGroupClick: (GroupEntry) -> Unit,
    onGroupLongClick: (GroupEntry) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                onClick = { onGroupClick(group) },
                onLongClick = { onGroupLongClick(group) }
            )
            .padding(4.dp)
            .background(Color.LightGray, RoundedCornerShape(8.dp))
            .padding(8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = group.name,
            style = MaterialTheme.typography.bodyLarge
        )

        Spacer(
            modifier = Modifier
                .size(32.dp)
                .background(Color(group.color), CircleShape)
        )
    }
}

@Preview
@Composable
fun GroupsListPreview() {
    val groups = listOf(
        GroupEntry("1", "Food", RED.toArgb()),
        GroupEntry("2", "Transport", GREEN.toArgb()),
        GroupEntry("3", "Entertainment", YELLOW.toArgb())
    )
    GroupsList(groups) {}
}
