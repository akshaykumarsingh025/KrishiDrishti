package com.aikosh.krishidrishti.ui.screens.encyclopedia

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aikosh.krishidrishti.domain.model.Crop
import com.aikosh.krishidrishti.domain.model.Disease
import com.aikosh.krishidrishti.domain.usecase.GetCropInfoUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EncyclopediaViewModel @Inject constructor(
    private val getCropInfoUseCase: GetCropInfoUseCase
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val crops: StateFlow<List<Crop>> = _searchQuery.flatMapLatest { query ->
        if (query.isBlank()) {
            getCropInfoUseCase()
        } else {
            MutableStateFlow(emptyList())
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _selectedCrop = MutableStateFlow<Crop?>(null)
    val selectedCrop: StateFlow<Crop?> = _selectedCrop.asStateFlow()

    private val _diseases = MutableStateFlow<List<Disease>>(emptyList())
    val diseases: StateFlow<List<Disease>> = _diseases.asStateFlow()

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun selectCrop(cropId: String) {
        viewModelScope.launch {
            _selectedCrop.value = getCropInfoUseCase.getById(cropId)
            getCropInfoUseCase.getDiseases(cropId).collect {
                _diseases.value = it
            }
        }
    }
}
