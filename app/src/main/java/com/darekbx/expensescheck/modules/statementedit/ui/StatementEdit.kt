package com.darekbx.expensescheck.modules.statementedit.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.darekbx.expensescheck.R
import com.darekbx.expensescheck.model.ExpenseEntry
import com.darekbx.expensescheck.modules.ErrorDialog
import com.darekbx.expensescheck.modules.LoadingBox
import com.darekbx.expensescheck.modules.statementedit.StatementEditState
import com.darekbx.expensescheck.modules.statementedit.StatementEditViewModel
import com.darekbx.expensescheck.modules.theme.ExpensesCheckTheme
import com.darekbx.expensescheck.modules.theme.GREEN
import com.darekbx.expensescheck.modules.theme.RED
import com.darekbx.expensescheck.modules.theme.RED_LIGHT
import org.koin.androidx.compose.koinViewModel
import kotlin.math.abs

enum class SortingType {
    AMOUNT, DATE
}

enum class SortingOrder {
    ASCENDING, DESCENDING
}

@Composable
fun StatementEdit(
    statementId: String,
    statementDate: String,
    openStatistics: (String) -> Unit = { },
    viewModel: StatementEditViewModel = koinViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    LaunchedEffect(statementId) {
        viewModel.fetchExpenses(statementId)
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        floatingActionButton = {
            FloatingActionButton(
                onClick = { openStatistics(statementId) },
                content = { Icon(painterResource(R.drawable.ic_chart), contentDescription = "Statistics") }
            )
        }
    ) { innerPadding ->
        when (val state = uiState) {
            is StatementEditState.Success -> {
                StatementEditContent(
                    modifier = Modifier.padding(innerPadding),
                    expenses = state.statements,
                    statementDate = statementDate,
                    onUpdateExcludedExpense = { expense, excluded ->
                        viewModel.updateExcludedExpense(expense, excluded)
                    }
                )
            }

            is StatementEditState.Error -> {
                ErrorDialog(exception = state.exception) {
                    viewModel.resetState()
                }
            }

            is StatementEditState.Loading -> LoadingBox()
            is StatementEditState.Idle -> {}
        }
    }
}

@Composable
private fun StatementEditContent(
    modifier: Modifier = Modifier,
    statementDate: String,
    expenses: List<ExpenseEntry>,
    onUpdateExcludedExpense: (ExpenseEntry, Boolean) -> Unit = { _, _ -> }
) {
    val filterText = remember { mutableStateOf("") }
    val sortingType = remember { mutableStateOf(SortingType.DATE) }
    val sortingOrder = remember { mutableStateOf(SortingOrder.ASCENDING) }

    Column(
        modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {

        Header(statementDate, expenses)

        Column(
            Modifier
                .padding(start = 8.dp, end = 8.dp, bottom = 8.dp, top = 4.dp)
                .shadow(4.dp)
                .background(Color.White, RoundedCornerShape(8.dp))
        ) {

            FilteringRow(filterText)
            SortingBox(sortingType, sortingOrder)

            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 4.dp, end = 4.dp, bottom = 4.dp)
            ) {
                items(
                    expenses
                        .sortByTypeAndOrder(sortingType.value, sortingOrder.value)
                        .applyFilter(filterText.value)
                ) { expense ->
                    StatementEditItem(
                        expense = expense,
                        onUpdateExcludedExpense = onUpdateExcludedExpense
                    )
                }
            }
        }
    }

}

@Composable
private fun Header(
    statementDate: String,
    expenses: List<ExpenseEntry>
) {
    val incomingTotal = remember {
        expenses
            .filter { !it.excluded && it.amount > 0 }
            .sumOf { it.amount }
    }
    val outgoingTotal = remember {
        expenses
            .filter { !it.excluded && it.amount < 0 }
            .sumOf { it.amount }
    }
    val total = remember {
        expenses
            .filterNot { it.excluded }
            .sumOf { it.amount }
    }
    Box(
        Modifier
            .fillMaxWidth()
            .padding(8.dp)
            .shadow(4.dp)
            .background(Color(50, 90, 230), RoundedCornerShape(8.dp))
    ) {
        Column(Modifier.fillMaxWidth()) {
            Text(
                modifier = Modifier.padding(8.dp),
                text = buildAnnotatedString {
                    append("Statement from: ")
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                        append(statementDate)
                    }
                },
                color = MaterialTheme.colorScheme.background,
                style = MaterialTheme.typography.titleLarge,
            )
            HorizontalDivider()
            Text(
                modifier = Modifier.padding(start = 8.dp, end = 8.dp, top = 2.dp),
                text = buildAnnotatedString {
                    append("Incoming: ")
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = GREEN)) {
                        append("%,.2fzł".format(incomingTotal))
                    }
                },
                color = MaterialTheme.colorScheme.background,
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                modifier = Modifier.padding(start = 8.dp, end = 8.dp),
                text = buildAnnotatedString {
                    append("Outgoing: ")
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = RED_LIGHT)) {
                        append("%,.2fzł".format(outgoingTotal))
                    }
                },
                color = MaterialTheme.colorScheme.background,
                style = MaterialTheme.typography.titleMedium,
            )
            val diffColor = if (total < 0) RED_LIGHT else GREEN
            Text(
                modifier = Modifier.padding(start = 8.dp, end = 8.dp),
                text = buildAnnotatedString {
                    append("Difference: ")
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold, color = diffColor)) {
                        append("%,.2fzł".format(total))
                    }
                },
                color = MaterialTheme.colorScheme.background,
                style = MaterialTheme.typography.titleMedium,
            )
            Text(
                modifier = Modifier.padding(start = 8.dp, end = 8.dp, bottom = 8.dp),
                text = buildAnnotatedString {
                    append("Operations: ")
                    withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                        append("${expenses.size}")
                    }
                },
                color = MaterialTheme.colorScheme.background,
                style = MaterialTheme.typography.titleSmall,
            )
        }
    }
}

@Composable
private fun FilteringRow(filterText: MutableState<String>) {
    OutlinedTextField(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 8.dp, end = 8.dp, bottom = 8.dp),
        label = { Text("Filter by keyword") },
        value = filterText.value,
        trailingIcon = {
            if (filterText.value.isNotEmpty()) {
                val focusManager = LocalFocusManager.current
                Icon(
                    imageVector = Icons.Default.Close,
                    contentDescription = "Clear filter",
                    modifier = Modifier
                        .padding(end = 8.dp)
                        .clickable {
                            filterText.value = ""
                            focusManager.clearFocus()
                        }
                )
            }
        },
        onValueChange = { filterText.value = it }
    )
}

@Composable
private fun SortingBox(
    sortingType: MutableState<SortingType>,
    sortingOrder: MutableState<SortingOrder>
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 8.dp, end = 8.dp)
    ) {
        Text(text = "Sort by: ")
        Row(
            Modifier
                .padding(start = 8.dp)
                .clickable {
                    if (sortingType.value == SortingType.AMOUNT) {
                        sortingOrder.value =
                            if (sortingOrder.value == SortingOrder.ASCENDING) SortingOrder.DESCENDING
                            else SortingOrder.ASCENDING
                    } else {
                        sortingType.value = SortingType.AMOUNT
                    }
                }
        ) {
            Text(text = "Amount", textDecoration = TextDecoration.Underline)
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = "Sort Icon",
                modifier = Modifier.alpha(if (sortingType.value == SortingType.AMOUNT) 1F else 0F),
            )
        }
        Row(
            Modifier
                .padding(start = 8.dp)
                .clickable {
                    if (sortingType.value == SortingType.DATE) {
                        sortingOrder.value =
                            if (sortingOrder.value == SortingOrder.ASCENDING) SortingOrder.DESCENDING
                            else SortingOrder.ASCENDING
                    } else {
                        sortingType.value = SortingType.DATE
                    }
                }
        ) {
            Text(text = "Date", textDecoration = TextDecoration.Underline)
            Icon(
                imageVector = Icons.Default.KeyboardArrowDown,
                contentDescription = "Sort Icon",
                modifier = Modifier.alpha(if (sortingType.value == SortingType.DATE) 1F else 0F),
            )
        }
    }
}

private fun List<ExpenseEntry>.sortByTypeAndOrder(
    sortingType: SortingType,
    sortingOrder: SortingOrder
) = when (sortingType) {
    SortingType.AMOUNT -> {
        if (sortingOrder == SortingOrder.ASCENDING) {
            this.sortedBy { abs(it.amount) }
        } else {
            this.sortedByDescending { abs(it.amount) }
        }
    }

    SortingType.DATE -> {
        if (sortingOrder == SortingOrder.ASCENDING) {
            this.sortedBy { it.transactionDate }
        } else {
            this.sortedByDescending { it.transactionDate }
        }
    }
}

private fun List<ExpenseEntry>.applyFilter(filterText: String): List<ExpenseEntry> {
    if (filterText.isEmpty()) return this
    return this.filter {
        it.title.contains(filterText, ignoreCase = true) ||
                it.description.contains(filterText, ignoreCase = true) ||
                it.amount.toString().contains(filterText, ignoreCase = true)
    }
}

@Composable
private fun StatementEditItem(
    expense: ExpenseEntry,
    onUpdateExcludedExpense: (ExpenseEntry, Boolean) -> Unit = { _, _ -> }
) {
    var excluded by rememberSaveable(expense.id) { mutableStateOf(expense.excluded) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(IntrinsicSize.Max)
    ) {
        Column(
            modifier = Modifier
                .weight(1F)
                .padding(top = 4.dp, bottom = 4.dp, start = 4.dp)
                .background(
                    Color.LightGray,
                    RoundedCornerShape(topStart = 8.dp, bottomStart = 8.dp)
                )
                .padding(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    modifier = Modifier,
                    text = expense.title,
                    style = MaterialTheme.typography.titleSmall
                )
                Text(
                    modifier = Modifier,
                    text = "${expense.amount}zł",
                    fontWeight = FontWeight.Bold,
                    color = if (expense.amount < 0) RED else GREEN,
                    style = MaterialTheme.typography.titleSmall
                )
            }
            Text(
                modifier = Modifier,
                text = expense.description,
                style = MaterialTheme.typography.bodySmall
            )
            Text(
                modifier = Modifier,
                text = expense.transactionDate,
                fontWeight = FontWeight.Bold,
                style = MaterialTheme.typography.labelSmall
            )
        }
        Box(
            modifier = Modifier
                .padding(top = 4.dp, bottom = 4.dp, end = 4.dp)
                .background(
                    if (excluded) Color(200, 150, 160) else Color(160, 200, 190),
                    RoundedCornerShape(topEnd = 8.dp, bottomEnd = 8.dp)
                )
                .fillMaxHeight(),
            contentAlignment = Alignment.Center
        ) {
            Checkbox(
                checked = !excluded,
                onCheckedChange = { isChecked ->
                    excluded = !isChecked
                    onUpdateExcludedExpense(expense, !isChecked)
                }
            )
        }
    }
}

@Preview
@Composable
private fun StatementListPreview() {
    ExpensesCheckTheme(darkTheme = false) {
        Surface {
            StatementEditContent(
                statementDate = "2025.07",
                expenses = listOf(
                    ExpenseEntry(
                        id = "1",
                        amount = "-3900.00".toDouble(),
                        title = "PRZELEW KRAJOWY",
                        description = "11 2222 3333 4444 5555 6666 0000 Jan Kowlski Nowa\nBankowość Internetowa Opłaty za maj",
                        transactionDate = "2025.04.29",
                        excluded = false
                    ),
                    ExpenseEntry(
                        id = "2",
                        amount = "-421.32".toDouble(),
                        title = "BLIK",
                        description = "11 2222 3333 4444 5555 6666 0000 Bankowość Internetowa Opłaty za maj",
                        transactionDate = "2025.04.20",
                        excluded = false
                    ),
                    ExpenseEntry(
                        id = "3",
                        amount = "10421.32".toDouble(),
                        title = "BLIK",
                        description = "11 2222 3333 4444 5555 6666 0000 Bankowość Internetowa Opłaty za maj",
                        transactionDate = "2025.04.22",
                        excluded = false
                    )
                )
            )
        }
    }
}
