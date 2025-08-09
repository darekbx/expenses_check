package com.darekbx.expensescheck.modules.pdfexport.summary

import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Rect
import androidx.core.graphics.createBitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.darekbx.expensescheck.domain.SaveEntiesUseCase
import com.darekbx.expensescheck.model.PdfEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

sealed class SummaryState {
    object ImportDone: SummaryState()
    object Loading : SummaryState()
    object Idle : SummaryState()
}

class SummaryViewModel(private val saveEntiesUseCase: SaveEntiesUseCase): ViewModel() {

    private val _uiState = MutableStateFlow<SummaryState>(SummaryState.Idle)
    val uiState: StateFlow<SummaryState> = _uiState.asStateFlow()

    fun saveEntries(entries: List<PdfEntry>) {
        viewModelScope.launch {
            _uiState.value = SummaryState.Loading
            saveEntiesUseCase(entries)
            _uiState.value = SummaryState.ImportDone
        }
    }

    /**
     * Crop statements summary from first page
     */
    fun cropBitmap(bitmap: Bitmap): Bitmap {
        val (width, height) = bitmap.width to bitmap.height
        val (cropWidth, cropHeight) = width / 2 to height / 2
        val croppedBitmap = createBitmap(cropWidth, cropHeight - cropHeight / 2)
        Canvas(croppedBitmap).apply {
            val srcRect = Rect(width - cropWidth, cropHeight / 2, width, cropHeight)
            val destRect = Rect(0, 0, cropWidth, cropHeight - cropHeight / 2)
            drawBitmap(bitmap, srcRect, destRect, null)
        }
        return croppedBitmap
    }
}