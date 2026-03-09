package com.aikosh.krishidrishti.ui.screens.scan

import android.graphics.Bitmap
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aikosh.krishidrishti.domain.model.ScanResult
import com.aikosh.krishidrishti.domain.usecase.ClassifyDiseaseUseCase
import com.aikosh.krishidrishti.domain.usecase.GetScanHistoryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class ScanUiState(
    val isLoading: Boolean = false,
    val scanComplete: Boolean = false,
    val scanId: Long? = null,
    val error: String? = null
)

@HiltViewModel
class ScanViewModel @Inject constructor(
    private val classifyDiseaseUseCase: ClassifyDiseaseUseCase,
    private val getScanHistoryUseCase: GetScanHistoryUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(ScanUiState())
    val uiState: StateFlow<ScanUiState> = _uiState.asStateFlow()

    fun classifyImage(bitmap: Bitmap, imagePath: String = "") {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, error = null)
            try {
                val result = classifyDiseaseUseCase(bitmap, imagePath)
                val savedId = getScanHistoryUseCase.save(result)
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    scanComplete = true,
                    scanId = savedId
                )
            } catch (e: Exception) {
                _uiState.value = _uiState.value.copy(
                    isLoading = false,
                    error = e.message ?: "Unknown error"
                )
            }
        }
    }

    fun resetState() {
        _uiState.value = ScanUiState()
    }
}
