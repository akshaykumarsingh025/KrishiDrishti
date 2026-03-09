package com.aikosh.krishidrishti.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "scan_history")
data class ScanHistoryEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val imagePath: String,
    val diseaseName: String,
    val diseaseDisplayName: String,
    val confidence: Float,
    val cropName: String,
    val isHealthy: Boolean,
    val latitude: Double?,
    val longitude: Double?,
    val timestamp: Long = System.currentTimeMillis(),
    val notes: String = ""
)
