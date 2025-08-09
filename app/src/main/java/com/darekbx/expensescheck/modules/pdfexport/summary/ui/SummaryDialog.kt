package com.darekbx.expensescheck.modules.pdfexport.summary.ui

import android.graphics.Bitmap
import android.graphics.Color
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.core.graphics.createBitmap
import com.darekbx.expensescheck.model.ImportSummary
import com.darekbx.expensescheck.modules.LoadingBox
import com.darekbx.expensescheck.modules.pdfexport.summary.SummaryState
import com.darekbx.expensescheck.modules.pdfexport.summary.SummaryViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun SummaryDialog(
    importSummary: ImportSummary,
    firstPage: Bitmap?,
    viewModel: SummaryViewModel = koinViewModel(),
    onBack: () -> Unit = { },
    onDismiss: () -> Unit = { }
) {
    val uiState by viewModel.uiState.collectAsState()
    var cutOffImage by remember { mutableStateOf<Bitmap?>(null) }

    LaunchedEffect(importSummary) {
        firstPage?.let {
            cutOffImage = viewModel.cropBitmap(firstPage)
        }
    }

    when (uiState) {
        SummaryState.ImportDone -> onBack()
        SummaryState.Loading -> LoadingBox()
        SummaryState.Idle -> {}
    }

    AlertDialog(
        properties = DialogProperties(dismissOnBackPress = false, dismissOnClickOutside = false),
        onDismissRequest = onDismiss,
        title = { Text("Import Summary") },
        text = {
            Column {
                SummaryContent(importSummary)
                cutOffImage?.let {
                    Image(
                        it.asImageBitmap(),
                        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                        contentScale = ContentScale.FillWidth,
                        contentDescription = "statements_part"
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = { viewModel.saveEntries(importSummary.entries) }) {
                Text("Confirm")
            }
        },
        dismissButton = {
            Button(onClick = onBack) {
                Text("Undo")
            }
        }
    )
}

@Composable
private fun SummaryContent(importSummary: ImportSummary) {
    Text(
        text = buildAnnotatedString {
            append("Entries count: ")
            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                append("${importSummary.expensesCount}\n")
            }
            append("Incoming amount: ")
            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                append(importSummary.formattedIncomingAmount())
            }
            append("\n")
            append("Outgoing amount: ")
            withStyle(SpanStyle(fontWeight = FontWeight.Bold)) {
                append(importSummary.formattedOutgoingAmount())
            }
        }
    )
}

@Preview
@Composable
fun SummaryContentPreview() {
    val summary = ImportSummary(
        expensesCount = 5,
        incomingAmount = 150.0,
        outgoingAmount = -50.0,
        entries = emptyList()
    )
    SummaryDialog(
        importSummary = summary,
        firstPage = createBitmap(100, 100).apply {
            eraseColor(Color.LTGRAY)
        }
    )
}
