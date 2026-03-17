package com.pdftools.app.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class MergePdfUiState(
    val selectedPdfs: List<Pair<Uri, String>> = emptyList(),
    val isMerging: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null,
    val outputFilePath: String? = null
)

class MergePdfViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(MergePdfUiState())
    val uiState: StateFlow<MergePdfUiState> = _uiState

    fun addPdfs(context: Context, uris: List<Uri>) {
        val current = _uiState.value.selectedPdfs.toMutableList()
        uris.forEach { uri ->
            val name = getFileNameFromUri(context, uri) ?: "document.pdf"
            if (current.none { it.first == uri }) {
                current.add(Pair(uri, name))
            }
        }
        _uiState.value = _uiState.value.copy(selectedPdfs = current)
    }

    fun removePdf(uri: Uri) {
        val current = _uiState.value.selectedPdfs.toMutableList()
        current.removeAll { it.first == uri }
        _uiState.value = _uiState.value.copy(selectedPdfs = current)
    }

    fun clearAll() {
        _uiState.value = MergePdfUiState()
    }

    fun resetSuccess() {
        _uiState.value = _uiState.value.copy(isSuccess = false)
    }

    fun mergePdfs(context: Context, fileName: String) {
        val pdfs = _uiState.value.selectedPdfs
        if (pdfs.size < 2) {
            _uiState.value = _uiState.value.copy(
                errorMessage = "Please select at least 2 PDFs to merge"
            )
            return
        }

        _uiState.value = _uiState.value.copy(isMerging = true, errorMessage = null)

        viewModelScope.launch {
            try {
                val outputPath = com.pdftools.app.utils.PdfUtils.mergePdfs(
                    context = context,
                    pdfUris = pdfs.map { it.first },
                    fileName = fileName
                )
                _uiState.value = _uiState.value.copy(
                    isMerging = false,
                    isSuccess = true,
                    outputFilePath = outputPath
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isMerging = false,
                    errorMessage = e.message ?: "Merge failed"
                )
            }
        }
    }

    private fun getFileNameFromUri(context: Context, uri: Uri): String? {
        val cursor = context.contentResolver.query(uri, null, null, null, null)
        return cursor?.use {
            val nameIndex = it.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME)
            it.moveToFirst()
            it.getString(nameIndex)
        }
    }
}