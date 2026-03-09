package com.aikosh.krishidrishti.domain.model

data class Disease(
    val id: String,
    val cropId: String,
    val displayNameEn: String,
    val displayNameHi: String,
    val displayNameTa: String,
    val displayNameTe: String,
    val displayNameKn: String,
    val displayNameMr: String,
    val displayNameBn: String,
    val displayNameGu: String,
    val symptomsEn: String,
    val symptomsHi: String,
    val causativeAgent: String,
    val chemicalTreatment: String,
    val organicTreatment: String,
    val preventionTips: String,
    val severity: String,
    val spreadMode: String
) {
    fun getDisplayName(languageCode: String): String {
        return when (languageCode) {
            "hi" -> displayNameHi
            "ta" -> displayNameTa
            "te" -> displayNameTe
            "kn" -> displayNameKn
            "mr" -> displayNameMr
            "bn" -> displayNameBn
            "gu" -> displayNameGu
            else -> displayNameEn
        }
    }
}
