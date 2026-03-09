package com.aikosh.krishidrishti.domain.usecase

import com.aikosh.krishidrishti.data.repository.SoilRepository
import com.aikosh.krishidrishti.domain.model.FertilizerRecommendation
import javax.inject.Inject

class CalculateFertilizerUseCase @Inject constructor(
    private val soilRepository: SoilRepository
) {
    suspend operator fun invoke(cropId: String, season: String): FertilizerRecommendation? {
        return soilRepository.getFertilizerRecommendation(cropId, season)
    }

    suspend fun getCropsWithRules(): List<String> {
        return soilRepository.getAllCropsWithRules()
    }
}
