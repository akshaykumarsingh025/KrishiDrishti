package com.aikosh.krishidrishti.domain.model

data class FertilizerRecommendation(
    val cropId: String,
    val season: String,
    val ureaPerAcre: Float,
    val dapPerAcre: Float,
    val mopPerAcre: Float,
    val sspPerAcre: Float,
    val npkRatio: String,
    val applicationSchedule: String,
    val organicAlternative: String,
    val micronutrientTips: String
)
