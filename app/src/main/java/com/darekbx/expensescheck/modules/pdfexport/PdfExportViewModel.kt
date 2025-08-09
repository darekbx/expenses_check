package com.darekbx.expensescheck.modules.pdfexport

import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.Color
import android.graphics.pdf.PdfRenderer
import android.net.Uri
import androidx.core.graphics.createBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.darekbx.expensescheck.BuildConfig
import com.darekbx.expensescheck.domain.ExtractPdfUseCase
import com.darekbx.expensescheck.model.ImportSummary
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

sealed class PdfExportState {
    data class PdfLoaded(val pdfRenderer: PdfRenderer) : PdfExportState()
    data class Error(val exception: Exception) : PdfExportState()
    data class ExtractFinished(val summary: ImportSummary, val firstPage: Bitmap?) : PdfExportState()
    object Loading : PdfExportState()
    object Idle : PdfExportState()
}

class PdfExportViewModel(
    private val contentResolver: ContentResolver,
    private val extractPdfUseCase: ExtractPdfUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow<PdfExportState>(PdfExportState.Idle)
    val uiState: StateFlow<PdfExportState> = _uiState.asStateFlow()

    private var pdfRenderer: PdfRenderer? = null

    fun extractPages(pages: List<Int>) {
        viewModelScope.launch {
            _uiState.value = PdfExportState.Loading
            pdfRenderer?.let { renderer ->
                try {
                    val firstPage = extractPage(pages.first())
                    val summary = extractPdfUseCase(renderer, pages)
                    _uiState.value = PdfExportState.ExtractFinished(summary, firstPage)
                } catch (e: Exception) {
                    if (BuildConfig.DEBUG) {
                        e.printStackTrace()
                    }
                    _uiState.value = PdfExportState.Error(e)
                }
            } ?: run {
                _uiState.value =
                    PdfExportState.Error(IllegalStateException("PDF Renderer is not initialized"))
            }
        }
    }

    fun readPdf(uri: Uri) {
        viewModelScope.launch {
            _uiState.value = PdfExportState.Loading
            try {
                withContext(Dispatchers.IO) {
                    val pfd = contentResolver.openFileDescriptor(uri, MODE_READ)
                        ?: throw IllegalArgumentException("Cannot open file descriptor for URI: $uri")
                    pdfRenderer = PdfRenderer(pfd).also {
                        _uiState.value = PdfExportState.PdfLoaded(it)
                    }
                }
            } catch (e: Exception) {
                _uiState.value = PdfExportState.Error(e)
            }
        }
    }

    fun resetState() {
        _uiState.value = PdfExportState.Idle
    }

    private suspend fun extractPage(pageIndex: Int): Bitmap? {
        return withContext(Dispatchers.IO) {
            pdfRenderer?.openPage(pageIndex)?.use { page ->
                createBitmap(page.width, page.height).apply {
                    eraseColor(Color.WHITE)
                    page.render(this, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY)
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        pdfRenderer?.close()
    }

    companion object Companion {
        private const val MODE_READ = "r"
    }
}
