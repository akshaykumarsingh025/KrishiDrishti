package com.aikosh.krishidrishti.data.repository

import com.aikosh.krishidrishti.data.local.db.dao.FertilizerDao
import com.aikosh.krishidrishti.data.local.db.dao.SoilTestDao
import com.aikosh.krishidrishti.data.local.db.entity.FertilizerRuleEntity
import com.aikosh.krishidrishti.data.local.db.entity.SoilTestEntity
import com.aikosh.krishidrishti.domain.model.FertilizerRecommendation
import com.aikosh.krishidrishti.domain.model.SoilHealth
import com.aikosh.krishidrishti.domain.model.SoilTest
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SoilRepository @Inject constructor(
    private val soilTestDao: SoilTestDao,
    private val fertilizerDao: FertilizerDao
) {
    fun getAllSoilTests(): Flow<List<SoilTest>> {
        return soilTestDao.getAllTests().map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    suspend fun getSoilTestById(id: Long): SoilTest? {
        return soilTestDao.getTestById(id)?.toDomainModel()
    }

    fun getTestsByField(fieldName: String): Flow<List<SoilTest>> {
        return soilTestDao.getTestsByField(fieldName).map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    suspend fun saveSoilTest(soilTest: SoilTest): Long {
        return soilTestDao.insertTest(soilTest.toEntity())
    }

    suspend fun deleteSoilTest(soilTest: SoilTest) {
        soilTestDao.deleteTest(soilTest.toEntity())
    }

    fun getTestCount(): Flow<Int> {
        return soilTestDao.getTestCount()
    }

    suspend fun getFertilizerRecommendation(cropId: String, season: String): FertilizerRecommendation? {
        return fertilizerDao.getRuleForCrop(cropId, season)?.toDomainModel()
    }

    suspend fun getAllCropsWithRules(): List<String> {
        return fertilizerDao.getCropsWithRules()
    }

    suspend fun insertFertilizerRules(rules: List<FertilizerRecommendation>) {
        fertilizerDao.insertRules(rules.map { it.toEntity() })
    }

    fun analyzeSoil(nitrogen: Float, phosphorus: Float, potassium: Float, ph: Float, ec: Float, organicCarbon: Float, soilType: String): SoilHealth {
        var score = 0
        
        val nScore = when {
            nitrogen in 250f..400f -> 20
            nitrogen in 200f..450f -> 15
            nitrogen in 150f..500f -> 10
            else -> 5
        }
        
        val pScore = when {
            phosphorus in 50f..80f -> 20
            phosphorus in 30f..100f -> 15
            phosphorus in 20f..120f -> 10
            else -> 5
        }
        
        val kScore = when {
            potassium in 200f..300f -> 20
            potassium in 150f..350f -> 15
            potassium in 100f..400f -> 10
            else -> 5
        }
        
        val phScore = when {
            ph in 6.5f..7.5f -> 20
            ph in 6.0f..8.0f -> 15
            ph in 5.5f..8.5f -> 10
            else -> 5
        }
        
        val ocScore = when {
            organicCarbon >= 0.75f -> 10
            organicCarbon >= 0.5f -> 7
            organicCarbon >= 0.3f -> 4
            else -> 2
        }
        
        val ecScore = when {
            ec < 1f -> 10
            ec < 2f -> 7
            ec < 4f -> 4
            else -> 2
        }
        
        score = nScore + pScore + kScore + phScore + ocScore + ecScore
        
        val recommendations = mutableListOf<String>()
        
        if (nitrogen < 250) recommendations.add("Nitrogen is low. Consider applying urea or organic manures.")
        if (phosphorus < 50) recommendations.add("Phosphorus is low. Apply DAP or SSP.")
        if (potassium < 200) recommendations.add("Potassium is low. Apply MOP.")
        if (ph < 6.0) recommendations.add("Soil is acidic. Apply lime.")
        if (ph > 8.0) recommendations.add("Soil is alkaline. Apply gypsum.")
        if (organicCarbon < 0.5) recommendations.add("Organic carbon is low. Add compost or vermicompost.")
        if (ec > 2f) recommendations.add("EC is high. Improve drainage and reduce fertilizer application.")
        
        if (recommendations.isEmpty()) {
            recommendations.add("Soil is in good health. Maintain current practices.")
        }
        
        return SoilHealth(
            nitrogen = nitrogen,
            phosphorus = phosphorus,
            potassium = potassium,
            ph = ph,
            ec = ec,
            organicCarbon = organicCarbon,
            soilType = soilType,
            overallScore = score,
            grade = SoilHealth.calculateGrade(score),
            recommendations = recommendations
        )
    }

    private fun SoilTestEntity.toDomainModel(): SoilTest {
        return SoilTest(
            id = id,
            nitrogen = nitrogen,
            phosphorus = phosphorus,
            potassium = potassium,
            ph = ph,
            ec = ec,
            organicCarbon = organicCarbon,
            soilType = soilType,
            healthScore = healthScore,
            healthGrade = healthGrade,
            fieldName = fieldName,
            fieldSizeAcres = fieldSizeAcres,
            latitude = latitude,
            longitude = longitude,
            district = district,
            state = state,
            timestamp = timestamp,
            notes = notes
        )
    }

    private fun SoilTest.toEntity(): SoilTestEntity {
        return SoilTestEntity(
            id = id,
            nitrogen = nitrogen,
            phosphorus = phosphorus,
            potassium = potassium,
            ph = ph,
            ec = ec,
            organicCarbon = organicCarbon,
            soilType = soilType,
            healthScore = healthScore,
            healthGrade = healthGrade,
            fieldName = fieldName,
            fieldSizeAcres = fieldSizeAcres,
            latitude = latitude,
            longitude = longitude,
            district = district,
            state = state,
            timestamp = timestamp,
            notes = notes
        )
    }

    private fun FertilizerRuleEntity.toDomainModel(): FertilizerRecommendation {
        return FertilizerRecommendation(
            cropId = cropId,
            season = season,
            ureaPerAcre = ureaPerAcre,
            dapPerAcre = dapPerAcre,
            mopPerAcre = mopPerAcre,
            sspPerAcre = sspPerAcre,
            npkRatio = npkRatio,
            applicationSchedule = applicationSchedule,
            organicAlternative = organicAlternative,
            micronutrientTips = micronutrientTips
        )
    }

    private fun FertilizerRecommendation.toEntity(): FertilizerRuleEntity {
        return FertilizerRuleEntity(
            id = "${cropId}_$season",
            cropId = cropId,
            season = season,
            idealNitrogenMin = 0f,
            idealNitrogenMax = 0f,
            idealPhosphorusMin = 0f,
            idealPhosphorusMax = 0f,
            idealPotassiumMin = 0f,
            idealPotassiumMax = 0f,
            idealPhMin = 0f,
            idealPhMax = 0f,
            ureaPerAcre = ureaPerAcre,
            dapPerAcre = dapPerAcre,
            mopPerAcre = mopPerAcre,
            sspPerAcre = sspPerAcre,
            npkRatio = npkRatio,
            applicationSchedule = applicationSchedule,
            organicAlternative = organicAlternative,
            micronutrientTips = micronutrientTips
        )
    }
}
