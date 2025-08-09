package com.darekbx.expensescheck.modules.statementlist.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.darekbx.expensescheck.R
import com.darekbx.expensescheck.model.StatementEntry
import com.darekbx.expensescheck.modules.ErrorDialog
import com.darekbx.expensescheck.modules.LoadingBox
import com.darekbx.expensescheck.modules.statementlist.StatementListState
import com.darekbx.expensescheck.modules.statementlist.StatementListViewModel
import com.darekbx.expensescheck.modules.theme.ExpensesCheckTheme
import org.koin.androidx.compose.koinViewModel
import java.util.Locale

@Composable
fun StatementList(
    viewModel: StatementListViewModel = koinViewModel(),
    newStatement: () -> Unit,
    openStatement: (String, String) -> Unit = { _, _ -> },
    openStatistics: () -> Unit,
    openSettings: () -> Unit
) {
    Scaffold(
        modifier = Modifier.fillMaxSize(),
        floatingActionButton = {
            Column {
                FloatingActionButton(onClick = newStatement) {
                    Icon(Icons.Default.Add, contentDescription = "Add Expense")
                }
                Spacer(modifier = Modifier.height(16.dp))
                FloatingActionButton(onClick = openStatistics) {
                    Icon(
                        painter = painterResource(R.drawable.ic_chart),
                        contentDescription = "Statistics"
                    )
                }
                Spacer(modifier = Modifier.height(16.dp))
                FloatingActionButton(onClick = openSettings) {
                    Icon(Icons.Default.Settings, contentDescription = "Settings")
                }
            }
        }
    ) { innerPadding ->

        val uiState by viewModel.uiState.collectAsState()

        LaunchedEffect(Unit) {
            viewModel.fetchStatements()
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (val state = uiState) {
                is StatementListState.Success -> {
                    StatementsList(state.statements) { statement ->
                        openStatement(statement.id, statement.date)
                    }
                }

                is StatementListState.Error -> {
                    ErrorDialog(state.exception) {
                        viewModel.resetState()
                    }
                }

                StatementListState.Loading -> LoadingBox()
                StatementListState.Idle -> {}
            }
        }
    }
}

@Composable
private fun StatementsList(
    statements: List<StatementEntry>,
    openStatement: (StatementEntry) -> Unit = { },
) {
    Column(Modifier.fillMaxWidth()) {
        Text(
            modifier = Modifier.padding(8.dp),
            text = "StatementList",
            style = MaterialTheme.typography.titleLarge,
        )
        LazyColumn(
            modifier = Modifier
                .padding(start = 4.dp, end = 4.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            items(statements) { statement ->
                StatementItem(statement, openStatement)
            }
        }
    }
}

@Composable
private fun StatementItem(
    statement: StatementEntry,
    openStatement: (StatementEntry) -> Unit = { },
) {
    val diff = statement.incomingAmount - statement.outgoingAmount
    val labelColor = MaterialTheme.colorScheme.onBackground.copy(alpha = 0.8f)
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { openStatement(statement) }
            .padding(4.dp)
            .background(Color.LightGray, RoundedCornerShape(8.dp))
            .padding(8.dp),
        horizontalAlignment = Alignment.Start
    ) {
        Text(
            modifier = Modifier,
            text = statement.date,
            style = MaterialTheme.typography.titleMedium
        )
        Text(
            modifier = Modifier,
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = labelColor)) {
                    append("Difference: ")
                }
                withStyle(
                    SpanStyle(
                        fontWeight = FontWeight.Bold,
                        color =
                            if (diff < 0) Color(220, 20, 30)
                            else Color(20, 160, 30)
                    )
                ) {
                    append(String.format(locale = Locale.getDefault(), "%,.2fzł", diff))
                }
            },
            style = MaterialTheme.typography.labelMedium
        )
        Text(
            modifier = Modifier,
            text = buildAnnotatedString {
                withStyle(SpanStyle(color = labelColor)) {
                    append("Expenses count: ")
                }
                withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                    append("${statement.expensesCount}")
                }
            },
            style = MaterialTheme.typography.labelMedium
        )
    }
}

@Preview
@Composable
private fun StatementListPreview() {
    ExpensesCheckTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            StatementsList(statements = listOf(StatementEntry("1", "2023-10", 15200.0, 16105.56, 12)))
        }
    }
}
