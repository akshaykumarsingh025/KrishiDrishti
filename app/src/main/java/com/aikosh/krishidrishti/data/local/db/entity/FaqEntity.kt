package com.aikosh.krishidrishti.data.local.db.entity

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "faq",
    indices = [Index(value = ["questionEn"]), Index(value = ["category"])]
)
data class FaqEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val questionEn: String,
    val questionHi: String,
    val answerEn: String,
    val answerHi: String,
    val category: String,
    val cropRelated: String?,
    val source: String = "KCC"
)
