package com.aikosh.krishidrishti.ui.screens.soil

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aikosh.krishidrishti.domain.model.FertilizerRecommendation
import com.aikosh.krishidrishti.domain.model.SoilHealth
import com.aikosh.krishidrishti.domain.model.SoilTest
import com.aikosh.krishidrishti.domain.usecase.AnalyzeSoilUseCase
import com.aikosh.krishidrishti.domain.usecase.CalculateFertilizerUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SoilViewModel @Inject constructor(
    private val analyzeSoilUseCase: AnalyzeSoilUseCase,
    private val calculateFertilizerUseCase: CalculateFertilizerUseCase
) : ViewModel() {

    private val _soilHealth = MutableStateFlow<SoilHealth?>(null)
    val soilHealth: StateFlow<SoilHealth?> = _soilHealth.asStateFlow()

    private val _fertilizerRecommendation = MutableStateFlow<FertilizerRecommendation?>(null)
    val fertilizerRecommendation: StateFlow<FertilizerRecommendation?> = _fertilizerRecommendation.asStateFlow()

    fun analyzeSoil(
        nitrogen: Float,
        phosphorus: Float,
        potassium: Float,
        ph: Float,
        ec: Float,
        organicCarbon: Float,
        soilType: String
    ) {
        viewModelScope.launch {
            _soilHealth.value = analyzeSoilUseCase(
                nitrogen, phosphorus, potassium, ph, ec, organicCarbon, soilType
            )
        }
    }

    fun getFertilizerRecommendation(cropId: String, season: String) {
        viewModelScope.launch {
            _fertilizerRecommendation.value = calculateFertilizerUseCase(cropId, season)
        }
    }
}
