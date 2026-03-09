package com.aikosh.krishidrishti.ui.screens.scan

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aikosh.krishidrishti.data.repository.ScanRepository
import com.aikosh.krishidrishti.domain.model.ScanResult
import com.aikosh.krishidrishti.data.repository.CropRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ResultViewModel @Inject constructor(
    private val scanRepository: ScanRepository,
    private val cropRepository: CropRepository
) : ViewModel() {

    private val _scanResult = MutableStateFlow<ScanResult?>(null)
    val scanResult: StateFlow<ScanResult?> = _scanResult.asStateFlow()

    fun loadScanResult(scanId: Long) {
        viewModelScope.launch {
            val result = scanRepository.getScanById(scanId)
            result?.let { scan ->
                val disease = cropRepository.getDiseaseById(scan.diseaseName)
                _scanResult.value = scan.copy(disease = disease)
            }
        }
    }
}
