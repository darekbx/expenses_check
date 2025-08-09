package com.darekbx.expensescheck.modules.statistics

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.darekbx.expensescheck.model.ExpenseGroup
import com.darekbx.expensescheck.modules.ErrorDialog
import com.darekbx.expensescheck.modules.LoadingBox
import com.darekbx.expensescheck.modules.theme.ExpensesCheckTheme
import com.darekbx.expensescheck.modules.theme.GROUP_COLORS
import org.koin.androidx.compose.koinViewModel
import kotlin.math.min

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Statistics(statementId: String? = null, viewModel: StatisticsViewModel = koinViewModel()) {

    val uiState = viewModel.uiState.collectAsState()

    LaunchedEffect(Unit) {
        viewModel.fetchGroupExpenses(statementId)
    }

    Scaffold(
        topBar = {
            TopAppBar(title = {
                Text(
                    text = "Statistics",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.titleLarge
                )
            })
        }
    ) { innerPadding ->
        Box(
            Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            when (val state = uiState.value) {
                is StatisticsState.Success -> {
                    ExpensesChart(expenses = state.groups, total = state.total)
                }

                is StatisticsState.Error -> {
                    ErrorDialog(state.exception) {
                        viewModel.resetState()
                    }
                }

                StatisticsState.Idle -> {}
                StatisticsState.Loading -> LoadingBox()
            }
        }
    }
}

@Composable
fun ExpensesChart(expenses: List<ExpenseGroup>, total: Double) {
    if (expenses.isEmpty()) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            Text("No expenses found")
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(8.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(300.dp)
                .padding(start = 8.dp, end = 8.dp, bottom = 16.dp),
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val canvasWidth = size.width
                val canvasHeight = size.height
                val radius = min(canvasWidth, canvasHeight) / 2
                val center = Offset(canvasWidth / 2, canvasHeight / 2)
                val total = expenses.sumOf { it.total }
                var startAngle = 0f

                expenses.forEachIndexed { index, expenseGroup ->
                    val sweepAngle = (expenseGroup.total / total * 360f).toFloat()

                    drawArc(
                        color = GROUP_COLORS[index],
                        startAngle = startAngle,
                        sweepAngle = sweepAngle,
                        useCenter = true,
                        topLeft = Offset(center.x - radius, center.y - radius),
                        size = Size(radius * 2, radius * 2)
                    )

                    drawArc(
                        color = Color.Black,
                        startAngle = startAngle,
                        sweepAngle = sweepAngle,
                        useCenter = true,
                        topLeft = Offset(center.x - radius, center.y - radius),
                        size = Size(radius * 2, radius * 2),
                        style = Stroke(width = 4f)
                    )

                    startAngle += sweepAngle
                }
            }
        }

        Text(
            text = "Totally spent: %,.2fzł".format(total),
            modifier = Modifier.padding(4.dp),
            style = MaterialTheme.typography.titleLarge,
        )

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
        ) {
            items(expenses.zip(GROUP_COLORS)) { (expense, color) ->
                LegendItem(color, expense)
            }
        }
    }
}

@Composable
private fun LegendItem(
    color: Color,
    expense: ExpenseGroup
) {
    val displayLabel = if (expense.label.length > 35) {
        expense.label.take(35) + "..."
    } else {
        expense.label
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(4.dp)
            .background(Color.LightGray, RoundedCornerShape(8.dp))
            .padding(8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .background(color)
            )
            Text(
                text = displayLabel,
                modifier = Modifier
                    .weight(1f)
                    .padding(start = 8.dp),
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                style = MaterialTheme.typography.labelMedium
            )
            Text(
                text = "${expense.count} items",
                modifier = Modifier.padding(start = 8.dp),
                style = MaterialTheme.typography.labelMedium
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "%,.2fzł".format(expense.total),
                modifier = Modifier,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.labelSmall
            )
            Text(
                text = " (${"%.1f".format(expense.percentage)}% of total)",
                modifier = Modifier,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

@Preview
@Composable
fun ExpensesChartPreview() {
    val sampleExpenses = listOf(
        ExpenseGroup("Groceries", 450.0, 12, 5.0),
        ExpenseGroup("Entertainment", 220.0, 5, 5.0),
        ExpenseGroup("Bills", 780.0, 8, 5.0),
        ExpenseGroup("Transportation", 150.0, 10, 5.0),
        ExpenseGroup("Shopping", 340.0, 7, 5.0),
        ExpenseGroup("Restaurants", 260.0, 14, 5.0)
    )

    ExpensesCheckTheme {
        Surface(color = MaterialTheme.colorScheme.background) {
            ExpensesChart(expenses = sampleExpenses, total = 2200.0)
        }
    }
}
