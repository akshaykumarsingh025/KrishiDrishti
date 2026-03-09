package com.aikosh.krishidrishti.domain.model

data class SoilHealth(
    val nitrogen: Float,
    val phosphorus: Float,
    val potassium: Float,
    val ph: Float,
    val ec: Float,
    val organicCarbon: Float,
    val soilType: String,
    val overallScore: Int,
    val grade: String,
    val recommendations: List<String>,
    val fertilizerRecommendation: FertilizerRecommendation? = null
) {
    companion object {
        fun calculateGrade(score: Int): String {
            return when {
                score >= 80 -> "Excellent"
                score >= 60 -> "Good"
                score >= 40 -> "Fair"
                score >= 20 -> "Poor"
                else -> "Critical"
            }
        }
    }
}
