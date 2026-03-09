package com.aikosh.krishidrishti.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "crops")
data class CropEntity(
    @PrimaryKey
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
    val iconResName: String
)
