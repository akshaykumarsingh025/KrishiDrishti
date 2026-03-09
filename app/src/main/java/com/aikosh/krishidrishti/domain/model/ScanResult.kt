package com.aikosh.krishidrishti.domain.model

data class ScanResult(
    val id: Long = 0,
    val imagePath: String,
    val diseaseName: String,
    val diseaseDisplayName: String,
    val confidence: Float,
    val cropName: String,
    val isHealthy: Boolean,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val timestamp: Long = System.currentTimeMillis(),
    val notes: String = "",
    val disease: Disease? = null,
    val top3: List<Pair<String, Float>> = emptyList()
)
