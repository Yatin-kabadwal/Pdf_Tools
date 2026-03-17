package com.pdftools.app.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import java.io.File

data class ScannerUiState(
    val scannedPages: List<Bitmap> = emptyList(),
    val isConverting: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null,
    val outputFilePath: String? = null
)

class ScannerViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ScannerUiState())
    val uiState: StateFlow<ScannerUiState> = _uiState

    fun addScannedPage(bitmap: Bitmap) {
        val current = _uiState.value.scannedPages.toMutableList()
        current.add(bitmap)
        _uiState.value = _uiState.value.copy(scannedPages = current)
    }

    fun removePage(index: Int) {
        val current = _uiState.value.scannedPages.toMutableList()
        current.removeAt(index)
        _uiState.value = _uiState.value.copy(scannedPages = current)
    }

    fun clearAll() {
        _uiState.value = ScannerUiState()
    }

    fun resetSuccess() {
        _uiState.value = _uiState.value.copy(isSuccess = false)
    }

    fun convertToPdf(context: Context, fileName: String) {
        val pages = _uiState.value.scannedPages
        if (pages.isEmpty()) return

        _uiState.value = _uiState.value.copy(isConverting = true, errorMessage = null)

        viewModelScope.launch {
            try {
                // Save bitmaps to temp files then convert
                val tempUris = pages.mapIndexed { index, bitmap ->
                    val tempFile = File(context.cacheDir, "scan_page_$index.jpg")
                    tempFile.outputStream().use { out ->
                        bitmap.compress(Bitmap.CompressFormat.JPEG, 90, out)
                    }
                    Uri.fromFile(tempFile)
                }

                val outputPath = com.pdftools.app.utils.PdfUtils.imagesToPdf(
                    context = context,
                    imageUris = tempUris,
                    fileName = fileName
                )

                // Clean up temp files
                tempUris.forEach { uri ->
                    File(uri.path!!).delete()
                }

                _uiState.value = _uiState.value.copy(
                    isConverting = false,
                    isSuccess = true,
                    outputFilePath = outputPath
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isConverting = false,
                    errorMessage = e.message ?: "Conversion failed"
                )
            }
        }
    }
}