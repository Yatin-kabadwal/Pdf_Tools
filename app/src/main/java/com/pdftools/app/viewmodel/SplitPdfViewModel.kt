package com.pdftools.app.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class SplitPdfUiState(
    val selectedPdfUri: Uri? = null,
    val selectedPdfName: String = "",
    val totalPages: Int = 0,
    val fromPage: String = "1",
    val toPage: String = "1",
    val isSplitting: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null,
    val outputFilePath: String? = null
)

class SplitPdfViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(SplitPdfUiState())
    val uiState: StateFlow<SplitPdfUiState> = _uiState

    fun selectPdf(context: Context, uri: Uri) {
        val name = getFileName(context, uri) ?: "document.pdf"
        val pages = getPageCount(context, uri)
        _uiState.value = _uiState.value.copy(
            selectedPdfUri = uri,
            selectedPdfName = name,
            totalPages = pages,
            fromPage = "1",
            toPage = "$pages",
            isSuccess = false,
            errorMessage = null
        )
    }

    fun setFromPage(v: String) { _uiState.value = _uiState.value.copy(fromPage = v) }
    fun setToPage(v: String)   { _uiState.value = _uiState.value.copy(toPage = v) }
    fun clearAll()             { _uiState.value = SplitPdfUiState() }
    fun resetSuccess()         { _uiState.value = _uiState.value.copy(isSuccess = false) }

    fun split(context: Context, fileName: String) {
        val uri = _uiState.value.selectedPdfUri ?: return
        val from = _uiState.value.fromPage.toIntOrNull() ?: 1
        val to   = _uiState.value.toPage.toIntOrNull()   ?: _uiState.value.totalPages
        if (from < 1 || to > _uiState.value.totalPages || from > to) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Invalid page range. Total pages: ${_uiState.value.totalPages}"
            )
            return
        }
        _uiState.value = _uiState.value.copy(isSplitting = true, errorMessage = null)
        viewModelScope.launch {
            try {
                val path = com.pdftools.app.utils.PdfUtils.splitPdf(context, uri, fileName, from, to)
                _uiState.value = _uiState.value.copy(isSplitting = false, isSuccess = true, outputFilePath = path)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isSplitting = false, errorMessage = e.message ?: "Split failed")
            }
        }
    }

    private fun getFileName(context: Context, uri: Uri): String? {
        val cursor = context.contentResolver.query(uri, null, null, null, null)
        return cursor?.use {
            val i = it.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
            it.moveToFirst(); it.getString(i)
        }
    }

    private fun getPageCount(context: Context, uri: Uri): Int {
        return try {
            val tmp = java.io.File(context.cacheDir, "count_${System.currentTimeMillis()}.pdf")
            context.contentResolver.openInputStream(uri)?.use { ins -> tmp.outputStream().use { ins.copyTo(it) } }
            val doc = com.itextpdf.kernel.pdf.PdfDocument(com.itextpdf.kernel.pdf.PdfReader(tmp.absolutePath))
            val n = doc.numberOfPages
            doc.close(); tmp.delete(); n
        } catch (e: Exception) { 0 }
    }
}