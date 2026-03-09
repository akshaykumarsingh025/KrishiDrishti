package com.aikosh.krishidrishti.domain.usecase

import com.aikosh.krishidrishti.data.repository.SoilRepository
import com.aikosh.krishidrishti.domain.model.SoilHealth
import com.aikosh.krishidrishti.domain.model.SoilTest
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class AnalyzeSoilUseCase @Inject constructor(
    private val soilRepository: SoilRepository
) {
    operator fun invoke(
        nitrogen: Float,
        phosphorus: Float,
        potassium: Float,
        ph: Float,
        ec: Float,
        organicCarbon: Float,
        soilType: String
    ): SoilHealth {
        return soilRepository.analyzeSoil(nitrogen, phosphorus, potassium, ph, ec, organicCarbon, soilType)
    }

    fun getHistory(): Flow<List<SoilTest>> {
        return soilRepository.getAllSoilTests()
    }

    suspend fun saveTest(soilTest: SoilTest): Long {
        return soilRepository.saveSoilTest(soilTest)
    }

    suspend fun deleteTest(soilTest: SoilTest) {
        soilRepository.deleteSoilTest(soilTest)
    }

    fun getTestCount(): Flow<Int> {
        return soilRepository.getTestCount()
    }
}
