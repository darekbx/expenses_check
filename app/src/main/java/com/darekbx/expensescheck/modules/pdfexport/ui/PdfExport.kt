package com.darekbx.expensescheck.modules.pdfexport.ui

import android.graphics.pdf.PdfRenderer
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil3.ImageLoader
import coil3.compose.AsyncImage
import com.darekbx.expensescheck.R
import com.darekbx.expensescheck.modules.ErrorDialog
import com.darekbx.expensescheck.modules.LoadingBox
import com.darekbx.expensescheck.modules.pdfexport.PdfExportState
import com.darekbx.expensescheck.modules.pdfexport.PdfExportViewModel
import com.darekbx.expensescheck.modules.pdfexport.PdfPageRequest
import com.darekbx.expensescheck.modules.pdfexport.summary.ui.SummaryDialog
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

@Composable
fun PdfPreview(viewModel: PdfExportViewModel = koinViewModel(), onBack: () -> Unit = {}) {
    val pdfMimeType = "application/pdf"
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument(),
        onResult = { uri: Uri? ->
            uri?.let { viewModel.readPdf(it) }
        }
    )

    LaunchedEffect(Unit) {
        launcher.launch(arrayOf(pdfMimeType))
    }

    val hapticFeedback = LocalHapticFeedback.current
    val uiState by viewModel.uiState.collectAsState()

    when (val state = uiState) {
        is PdfExportState.PdfLoaded -> {
            PagesList(state.pdfRenderer) {
                viewModel.extractPages(it)
            }
        }

        is PdfExportState.ExtractFinished -> {
            SummaryDialog(
                importSummary = state.summary,
                firstPage = state.firstPage,
                onBack = {
                    hapticFeedback.performHapticFeedback(HapticFeedbackType.Confirm)
                    viewModel.resetState()
                    onBack()
                },
                onDismiss = { viewModel.resetState() }
            )
        }

        is PdfExportState.Error -> {
            ErrorDialog(exception = state.exception) {
                viewModel.resetState()
                onBack()
            }
        }

        is PdfExportState.Loading -> LoadingBox()
        is PdfExportState.Idle -> {}
    }
}

@Composable
private fun PagesList(pdfRenderer: PdfRenderer, onConfirm: (List<Int>) -> Unit = { }) {
    val selectedPages = remember { mutableStateListOf<Int>() }
        .also { it.addAll(0 until pdfRenderer.pageCount) }

    LazyColumn(
        Modifier
            .fillMaxWidth()
            .background(Color.LightGray)
            .padding(top = 42.dp, bottom = 48.dp),
        contentPadding = PaddingValues(8.dp)
    ) {
        stickyHeader {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 16.dp, end = 16.dp, top = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                ListHeader()
                Button(onClick = { onConfirm(selectedPages) }) {
                    Text(text = "Confirm")
                }
            }
        }
        items(pdfRenderer.pageCount) { page ->
            var selected by remember { mutableStateOf(selectedPages.contains(page)) }
            var secondPageMissingHack by remember { mutableStateOf("new_$page") }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(8.dp)
                    .clickable {
                        selected = !selected
                        if (selected) selectedPages.add(page)
                        else selectedPages.remove(page)
                    }
            ) {
                key(secondPageMissingHack) {
                    PageImage(page, pdfRenderer)
                }

                /**
                 * This is a hack to force recomposition of the second page
                 * because it's not being displayed at start.
                 */
                LaunchedEffect(page) {
                    if (page == 1) {
                        secondPageMissingHack = "updated_$page"
                    }
                }

                val color = if (selected) Color.Green else Color.Red
                val icon = if (selected) Icons.Default.Check else Icons.Default.Clear
                SelectedIcon(color, icon)
                PageIndex(page)
            }
        }
    }

}

@Composable
private fun PageImage(
    index: Int,
    pdfRenderer: PdfRenderer,
    pdfImageLoader: ImageLoader = koinInject(),
) {
    AsyncImage(
        model = PdfPageRequest(pdfRenderer, index),
        imageLoader = pdfImageLoader,
        contentDescription = "Page $index",
        placeholder = painterResource(R.drawable.ic_image),
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium),
        contentScale = ContentScale.FillWidth
    )
}

@Composable
private fun ListHeader() {
    Text(
        text = "Select pages to analyze",
        modifier = Modifier
            .background(
                Color.LightGray.copy(alpha = 0.75F),
                MaterialTheme.shapes.extraLarge
            )
            .padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 8.dp),
        style = MaterialTheme.typography.titleMedium
    )
}

@Composable
private fun BoxScope.SelectedIcon(
    color: Color,
    icon: ImageVector
) {
    Box(
        modifier = Modifier
            .align(Alignment.Center)
            .size(128.dp)
            .clip(CircleShape)
            .background(color.copy(alpha = 0.4F)),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            icon,
            modifier = Modifier.fillMaxSize(0.5F),
            contentDescription = "Selected"
        )
    }
}

@Composable
private fun BoxScope.PageIndex(index: Int) {
    Text(
        text = "Page ${index + 1}",
        modifier = Modifier
            .align(Alignment.BottomEnd)
            .background(Color.Black, RoundedCornerShape(bottomEnd = 12.dp))
            .padding(start = 8.dp, top = 2.dp, end = 8.dp, bottom = 2.dp),
        style = MaterialTheme.typography.labelSmall,
        color = Color.White
    )
}
