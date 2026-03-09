package com.aikosh.krishidrishti.data.repository

import com.aikosh.krishidrishti.data.local.db.dao.ScanHistoryDao
import com.aikosh.krishidrishti.data.local.db.entity.ScanHistoryEntity
import com.aikosh.krishidrishti.domain.model.ScanResult
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ScanRepository @Inject constructor(
    private val scanHistoryDao: ScanHistoryDao
) {
    fun getAllScans(): Flow<List<ScanResult>> {
        return scanHistoryDao.getAllScans().map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    fun getScansByCrop(crop: String): Flow<List<ScanResult>> {
        return scanHistoryDao.getScansByCrop(crop).map { entities ->
            entities.map { it.toDomainModel() }
        }
    }

    suspend fun getScanById(id: Long): ScanResult? {
        return scanHistoryDao.getScanById(id)?.toDomainModel()
    }

    suspend fun saveScan(scanResult: ScanResult): Long {
        return scanHistoryDao.insertScan(scanResult.toEntity())
    }

    suspend fun deleteScan(scan: ScanResult) {
        scanHistoryDao.deleteScan(scan.toEntity())
    }

    suspend fun clearHistory() {
        scanHistoryDao.clearHistory()
    }

    fun getScanCount(): Flow<Int> {
        return scanHistoryDao.getScanCount()
    }

    private fun ScanHistoryEntity.toDomainModel(): ScanResult {
        return ScanResult(
            id = id,
            imagePath = imagePath,
            diseaseName = diseaseName,
            diseaseDisplayName = diseaseDisplayName,
            confidence = confidence,
            cropName = cropName,
            isHealthy = isHealthy,
            latitude = latitude,
            longitude = longitude,
            timestamp = timestamp,
            notes = notes
        )
    }

    private fun ScanResult.toEntity(): ScanHistoryEntity {
        return ScanHistoryEntity(
            id = id,
            imagePath = imagePath,
            diseaseName = diseaseName,
            diseaseDisplayName = diseaseDisplayName,
            confidence = confidence,
            cropName = cropName,
            isHealthy = isHealthy,
            latitude = latitude,
            longitude = longitude,
            timestamp = timestamp,
            notes = notes
        )
    }
}
