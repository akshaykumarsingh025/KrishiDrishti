package com.aikosh.krishidrishti.domain.model

data class Crop(
    val id: String,
    val nameEn: String,
    val nameHi: String,
    val nameTa: String,
    val nameTe: String,
    val nameKn: String,
    val nameMr: String,
    val nameBn: String,
    val nameGu: String,
    val description: String,
    val season: String,
    val sowingMonths: String,
    val harvestMonths: String,
    val soilType: String,
    val waterNeeds: String,
    val iconResName: String = "",
    val diseases: List<Disease> = emptyList()
) {
    fun getName(languageCode: String): String {
        return when (languageCode) {
            "hi" -> nameHi
            "ta" -> nameTa
            "te" -> nameTe
            "kn" -> nameKn
            "mr" -> nameMr
            "bn" -> nameBn
            "gu" -> nameGu
            else -> nameEn
        }
    }
}
