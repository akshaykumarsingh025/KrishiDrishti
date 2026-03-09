package com.aikosh.krishidrishti.domain.usecase

import android.graphics.Bitmap
import com.aikosh.krishidrishti.data.ml.PlantDiseaseClassifier
import com.aikosh.krishidrishti.data.repository.CropRepository
import com.aikosh.krishidrishti.domain.model.Disease
import com.aikosh.krishidrishti.domain.model.ScanResult
import javax.inject.Inject

class ClassifyDiseaseUseCase @Inject constructor(
    private val classifier: PlantDiseaseClassifier,
    private val cropRepository: CropRepository
) {
    suspend operator fun invoke(bitmap: Bitmap, imagePath: String = ""): ScanResult {
        val classification = classifier.classify(bitmap)
        
        val diseaseInfo = cropRepository.getDiseaseById(classification.diseaseId)
        
        val displayName = diseaseInfo?.displayNameEn ?: classification.diseaseId
            .replace("___", " - ")
            .replace("_", " ")
        
        return ScanResult(
            imagePath = imagePath,
            diseaseName = classification.diseaseId,
            diseaseDisplayName = displayName,
            confidence = classification.confidence,
            cropName = classification.cropName,
            isHealthy = classification.isHealthy,
            disease = diseaseInfo,
            top3 = classification.top3.map { it.first to it.second },
            timestamp = System.currentTimeMillis()
        )
    }
}
