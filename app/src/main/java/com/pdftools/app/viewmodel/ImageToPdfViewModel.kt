package com.pdftools.app.viewmodel

import android.content.Context
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class ImageToPdfUiState(
    val selectedImages: List<Uri> = emptyList(),
    val isConverting: Boolean = false,
    val isSuccess: Boolean = false,
    val errorMessage: String? = null,
    val outputFilePath: String? = null
)

class ImageToPdfViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(ImageToPdfUiState())
    val uiState: StateFlow<ImageToPdfUiState> = _uiState

    fun addImages(uris: List<Uri>) {
        val current = _uiState.value.selectedImages.toMutableList()
        current.addAll(uris)
        _uiState.value = _uiState.value.copy(selectedImages = current)
    }

    fun removeImage(uri: Uri) {
        val current = _uiState.value.selectedImages.toMutableList()
        current.remove(uri)
        _uiState.value = _uiState.value.copy(selectedImages = current)
    }

    fun clearAll() {
        _uiState.value = ImageToPdfUiState()
    }

    fun convertToPdf(context: Context, fileName: String) {
        val images = _uiState.value.selectedImages
        if (images.isEmpty()) return

        _uiState.value = _uiState.value.copy(isConverting = true, errorMessage = null)

        viewModelScope.launch {
            try {
                val outputPath = com.pdftools.app.utils.PdfUtils.imagesToPdf(
                    context = context,
                    imageUris = images,
                    fileName = fileName
                )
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

    fun resetSuccess() {
        _uiState.value = _uiState.value.copy(isSuccess = false)
    }
}