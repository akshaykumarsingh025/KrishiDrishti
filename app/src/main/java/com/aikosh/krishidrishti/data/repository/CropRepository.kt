package com.aikosh.krishidrishti.data.repository

import com.aikosh.krishidrishti.data.local.db.dao.CropDao
import com.aikosh.krishidrishti.data.local.db.dao.DiseaseDao
import com.aikosh.krishidrishti.data.local.db.entity.CropEntity
import com.aikosh.krishidrishti.domain.model.Crop
import com.aikosh.krishidrishti.domain.model.Disease
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class CropRepository @Inject constructor(
    private val cropDao: CropDao,
    private val diseaseDao: DiseaseDao
) {
    fun getAllCrops(): Flow<List<Crop>> {
        return cropDao.getAllCrops().map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    suspend fun getCropById(id: String): Crop? {
        return cropDao.getCropById(id)?.toDomainModel()
    }

    suspend fun searchCrops(query: String): List<Crop> {
        return cropDao.searchCrops(query).map { it.toDomainModel() }
    }

    fun getDiseasesByCrop(cropId: String): Flow<List<Disease>> {
        return diseaseDao.getDiseasesByCrop(cropId).map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    suspend fun getDiseaseById(diseaseId: String): Disease? {
        return diseaseDao.getDiseaseById(diseaseId)?.toDomainModel()
    }

    suspend fun insertCrops(crops: List<Crop>) {
        cropDao.insertCrops(crops.map { it.toEntity() })
    }

    suspend fun insertDiseases(diseases: List<Disease>) {
        diseaseDao.insertDiseases(diseases.map { it.toEntity() })
    }

    private fun CropEntity.toDomainModel(): Crop {
        return Crop(
            id = id,
            nameEn = nameEn,
            nameHi = nameHi,
            nameTa = nameTa,
            nameTe = nameTe,
            nameKn = nameKn,
            nameMr = nameMr,
            nameBn = nameBn,
            nameGu = nameGu,
            description = description,
            season = season,
            sowingMonths = sowingMonths,
            harvestMonths = harvestMonths,
            soilType = soilType,
            waterNeeds = waterNeeds,
            iconResName = iconResName
        )
    }

    private fun Crop.toEntity(): CropEntity {
        return CropEntity(
            id = id,
            nameEn = nameEn,
            nameHi = nameHi,
            nameTa = nameTa,
            nameTe = nameTe,
            nameKn = nameKn,
            nameMr = nameMr,
            nameBn = nameBn,
            nameGu = nameGu,
            description = description,
            season = season,
            sowingMonths = sowingMonths,
            harvestMonths = harvestMonths,
            soilType = soilType,
            waterNeeds = waterNeeds,
            iconResName = iconResName
        )
    }

    private fun com.aikosh.krishidrishti.data.local.db.entity.DiseaseEntity.toDomainModel(): Disease {
        return Disease(
            id = id,
            cropId = cropId,
            displayNameEn = displayNameEn,
            displayNameHi = displayNameHi,
            displayNameTa = displayNameTa,
            displayNameTe = displayNameTe,
            displayNameKn = displayNameKn,
            displayNameMr = displayNameMr,
            displayNameBn = displayNameBn,
            displayNameGu = displayNameGu,
            symptomsEn = symptomsEn,
            symptomsHi = symptomsHi,
            causativeAgent = causativeAgent,
            chemicalTreatment = chemicalTreatment,
            organicTreatment = organicTreatment,
            preventionTips = preventionTips,
            severity = severity,
            spreadMode = spreadMode
        )
    }

    private fun Disease.toEntity(): com.aikosh.krishidrishti.data.local.db.entity.DiseaseEntity {
        return com.aikosh.krishidrishti.data.local.db.entity.DiseaseEntity(
            id = id,
            cropId = cropId,
            displayNameEn = displayNameEn,
            displayNameHi = displayNameHi,
            displayNameTa = displayNameTa,
            displayNameTe = displayNameTe,
            displayNameKn = displayNameKn,
            displayNameMr = displayNameMr,
            displayNameBn = displayNameBn,
            displayNameGu = displayNameGu,
            symptomsEn = symptomsEn,
            symptomsHi = symptomsHi,
            causativeAgent = causativeAgent,
            chemicalTreatment = chemicalTreatment,
            organicTreatment = organicTreatment,
            preventionTips = preventionTips,
            severity = severity,
            spreadMode = spreadMode
        )
    }
}
