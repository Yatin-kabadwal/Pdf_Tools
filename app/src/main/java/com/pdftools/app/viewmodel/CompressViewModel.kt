package com.pdftools.app.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class CompressUiState(
    val selectedPdfUri: Uri? = null,
    val selectedPdfName: String = "",
    val originalSizeKb: Long = 0L,
    val compressedSizeKb: Long = 0L,
    val compressionLevel: Float = 0.5f,
    val isCompressing: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null,
    val outputFilePath: String? = null
)

class CompressViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(CompressUiState())
    val uiState: StateFlow<CompressUiState> = _uiState

    fun selectPdf(context: Context, uri: Uri) {
        val name = getFileName(context, uri) ?: "document.pdf"
        val sizeKb = getFileSizeKb(context, uri)
        _uiState.value = _uiState.value.copy(
            selectedPdfUri = uri,
            selectedPdfName = name,
            originalSizeKb = sizeKb,
            isSuccess = false,
            errorMessage = null,
            outputFilePath = null
        )
    }

    fun setCompressionLevel(level: Float) {
        _uiState.value = _uiState.value.copy(compressionLevel = level)
    }

    fun clearAll() {
        _uiState.value = CompressUiState()
    }

    fun resetSuccess() {
        _uiState.value = _uiState.value.copy(isSuccess = false)
    }

    fun compress(context: Context, fileName: String) {
        val uri = _uiState.value.selectedPdfUri ?: return
        val quality = ((1f - _uiState.value.compressionLevel) * 100).toInt().coerceIn(5, 95)

        _uiState.value = _uiState.value.copy(isCompressing = true, errorMessage = null)

        viewModelScope.launch {
            try {
                val outputPath = com.pdftools.app.utils.PdfUtils.compressPdf(
                    context = context,
                    pdfUri = uri,
                    fileName = fileName,
                    quality = quality
                )
                val compressedSize = java.io.File(outputPath).length() / 1024
                _uiState.value = _uiState.value.copy(
                    isCompressing = false,
                    isSuccess = true,
                    outputFilePath = outputPath,
                    compressedSizeKb = compressedSize
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isCompressing = false,
                    errorMessage = e.message ?: "Compression failed"
                )
            }
        }
    }

    private fun getFileName(context: Context, uri: Uri): String? {
        val cursor = context.contentResolver.query(uri, null, null, null, null)
        return cursor?.use {
            val nameIndex = it.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
            it.moveToFirst()
            it.getString(nameIndex)
        }
    }

    private fun getFileSizeKb(context: Context, uri: Uri): Long {
        val cursor = context.contentResolver.query(uri, null, null, null, null)
        return cursor?.use {
            val sizeIndex = it.getColumnIndex(android.provider.OpenableColumns.SIZE)
            it.moveToFirst()
            it.getLong(sizeIndex) / 1024
        } ?: 0L
    }
}