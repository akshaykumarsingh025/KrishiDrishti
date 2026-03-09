package com.aikosh.krishidrishti.domain.usecase

import com.aikosh.krishidrishti.data.repository.ScanRepository
import com.aikosh.krishidrishti.domain.model.ScanResult
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetScanHistoryUseCase @Inject constructor(
    private val scanRepository: ScanRepository
) {
    operator fun invoke(): Flow<List<ScanResult>> {
        return scanRepository.getAllScans()
    }

    fun getByCrop(crop: String): Flow<List<ScanResult>> {
        return scanRepository.getScansByCrop(crop)
    }

    suspend fun save(scanResult: ScanResult): Long {
        return scanRepository.saveScan(scanResult)
    }

    suspend fun delete(scanResult: ScanResult) {
        scanRepository.deleteScan(scanResult)
    }

    suspend fun clear() {
        scanRepository.clearHistory()
    }

    fun getCount(): Flow<Int> {
        return scanRepository.getScanCount()
    }
}
