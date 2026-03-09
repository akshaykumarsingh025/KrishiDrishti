package com.aikosh.krishidrishti.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aikosh.krishidrishti.domain.model.ScanResult
import com.aikosh.krishidrishti.domain.usecase.GetScanHistoryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class HomeViewModel @Inject constructor(
    getScanHistoryUseCase: GetScanHistoryUseCase
) : ViewModel() {

    val recentScans: StateFlow<List<ScanResult>> = getScanHistoryUseCase()
        .map { it.take(10) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val scanCount: StateFlow<Int> = getScanHistoryUseCase.getCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)
}
