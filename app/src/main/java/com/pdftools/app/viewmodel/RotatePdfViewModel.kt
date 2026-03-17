package com.pdftools.app.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class RotatePdfUiState(
    val selectedPdfUri: Uri? = null,
    val selectedPdfName: String = "",
    val totalPages: Int = 0,
    val rotationDegrees: Int = 90,
    val isRotating: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null
)

class RotatePdfViewModel : ViewModel() {
    private val _uiState = MutableStateFlow(RotatePdfUiState())
    val uiState: StateFlow<RotatePdfUiState> = _uiState

    fun selectPdf(context: Context, uri: Uri) {
        val name = getFileName(context, uri) ?: "document.pdf"
        _uiState.value = _uiState.value.copy(
            selectedPdfUri = uri, selectedPdfName = name,
            isSuccess = false, errorMessage = null
        )
    }

    fun setRotation(deg: Int) { _uiState.value = _uiState.value.copy(rotationDegrees = deg) }
    fun clearAll()            { _uiState.value = RotatePdfUiState() }
    fun resetSuccess()        { _uiState.value = _uiState.value.copy(isSuccess = false) }

    fun rotate(context: Context, fileName: String) {
        val uri = _uiState.value.selectedPdfUri ?: return
        _uiState.value = _uiState.value.copy(isRotating = true, errorMessage = null)
        viewModelScope.launch {
            try {
                val path = com.pdftools.app.utils.PdfUtils.rotatePdf(
                    context, uri, fileName, _uiState.value.rotationDegrees
                )
                _uiState.value = _uiState.value.copy(isRotating = false, isSuccess = true)
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(isRotating = false, errorMessage = e.message ?: "Rotation failed")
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
}