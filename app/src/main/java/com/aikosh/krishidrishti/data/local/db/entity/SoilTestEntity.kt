package com.aikosh.krishidrishti.data.local.db.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "soil_tests")
data class SoilTestEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nitrogen: Float,
    val phosphorus: Float,
    val potassium: Float,
    val ph: Float,
    val ec: Float,
    val organicCarbon: Float,
    val soilType: String,
    val healthScore: Int,
    val healthGrade: String,
    val fieldName: String = "",
    val fieldSizeAcres: Float = 1f,
    val latitude: Double? = null,
    val longitude: Double? = null,
    val district: String = "",
    val state: String = "",
    val timestamp: Long = System.currentTimeMillis(),
    val notes: String = ""
)
