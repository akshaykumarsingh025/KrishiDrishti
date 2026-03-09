package com.aikosh.krishidrishti.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "fertilizer_rules")
data class FertilizerRuleEntity(
    @PrimaryKey
    val id: String,
    val cropId: String,
    val season: String,
    val idealNitrogenMin: Float,
    val idealNitrogenMax: Float,
    val idealPhosphorusMin: Float,
    val idealPhosphorusMax: Float,
    val idealPotassiumMin: Float,
    val idealPotassiumMax: Float,
    val idealPhMin: Float,
    val idealPhMax: Float,
    val ureaPerAcre: Float,
    val dapPerAcre: Float,
    val mopPerAcre: Float,
    val sspPerAcre: Float,
    val npkRatio: String,
    val applicationSchedule: String,
    val organicAlternative: String,
    val micronutrientTips: String
)
