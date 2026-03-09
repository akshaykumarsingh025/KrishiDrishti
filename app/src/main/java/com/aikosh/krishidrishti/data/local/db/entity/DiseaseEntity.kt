package com.aikosh.krishidrishti.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "diseases")
data class DiseaseEntity(
    @PrimaryKey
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
)
