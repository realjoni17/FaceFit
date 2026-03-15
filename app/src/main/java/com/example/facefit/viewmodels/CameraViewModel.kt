package com.example.facefit.viewmodels

import android.content.Context
import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.facefit.domain.models.DetectedFace
import com.example.facefit.domain.models.FaceFilter
import com.example.facefit.domain.models.FilterCatalog
import com.example.facefit.domain.repositories.FilterRepository
import com.example.facefit.utils.ImageCaptureHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class CameraUiState(
    val detectedFaces: List<DetectedFace> = emptyList(),
    val selectedFilter: FaceFilter = FilterCatalog.NONE,
    val isFrontCamera: Boolean = true,
    val capturedBitmap: Bitmap? = null,
    val captureSuccess: Boolean = false,
    val errorMessage: String? = null,
    val isProcessingCapture: Boolean = false,
    val imageWidth: Int = 0,
    val imageHeight: Int = 0
)


class CameraViewModel(
    private val filterRepository : FilterRepository
) : ViewModel(){

    private val _uiState = MutableStateFlow(CameraUiState())
    val uiState: StateFlow<CameraUiState> = _uiState.asStateFlow()

    val filters: List<FaceFilter> = getAllFilters()


    fun onFacesDetected(faces: List<DetectedFace>, imageWidth: Int, imageHeight: Int) {
        _uiState.value = _uiState.value.copy(
            detectedFaces = faces,
            imageWidth = imageWidth,
            imageHeight = imageHeight
        )
    }
    fun getAllFilters(): List<FaceFilter> = FilterCatalog.all

    fun selectFilter(filter: FaceFilter) {
        _uiState.value = _uiState.value.copy(selectedFilter = filter)

    }

    fun toggleCamera() {
        _uiState.value = _uiState.value.copy(
            isFrontCamera = !_uiState.value.isFrontCamera,
            detectedFaces = emptyList()
        )
    }

    fun capturePhoto(context: Context, bitmap: Bitmap) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isProcessingCapture = true)
            val path = ImageCaptureHelper.saveBitmapToGallery(context, bitmap)
            if (path != null) {
                filterRepository.saveCaptureRecord(_uiState.value.selectedFilter.id, path)
                _uiState.value = _uiState.value.copy(
                    captureSuccess = true,
                    isProcessingCapture = false
                )
            } else {
                _uiState.value = _uiState.value.copy(
                    errorMessage = "Failed to save photo",
                    isProcessingCapture = false
                )
            }
        }
    }

    fun clearCaptureSuccess() {
        _uiState.value = _uiState.value.copy(captureSuccess = false)
    }

    fun clearError() {
        _uiState.value = _uiState.value.copy(errorMessage = null)
    }


}