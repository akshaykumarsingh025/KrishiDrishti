package com.aikosh.krishidrishti.domain.usecase

import com.aikosh.krishidrishti.data.repository.CropRepository
import com.aikosh.krishidrishti.domain.model.Crop
import com.aikosh.krishidrishti.domain.model.Disease
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetCropInfoUseCase @Inject constructor(
    private val cropRepository: CropRepository
) {
    operator fun invoke(): Flow<List<Crop>> {
        return cropRepository.getAllCrops()
    }

    suspend fun getById(id: String): Crop? {
        return cropRepository.getCropById(id)
    }

    suspend fun search(query: String): List<Crop> {
        return cropRepository.searchCrops(query)
    }

    fun getDiseases(cropId: String): Flow<List<Disease>> {
        return cropRepository.getDiseasesByCrop(cropId)
    }
}
