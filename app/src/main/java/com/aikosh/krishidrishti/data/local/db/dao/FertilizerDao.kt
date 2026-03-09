package com.aikosh.krishidrishti.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.aikosh.krishidrishti.data.local.db.entity.FertilizerRuleEntity

@Dao
interface FertilizerDao {
    @Query("SELECT * FROM fertilizer_rules WHERE cropId = :cropId AND season = :season")
    suspend fun getRuleForCrop(cropId: String, season: String): FertilizerRuleEntity?

    @Query("SELECT * FROM fertilizer_rules WHERE cropId = :cropId")
    suspend fun getAllRulesForCrop(cropId: String): List<FertilizerRuleEntity>

    @Query("SELECT DISTINCT cropId FROM fertilizer_rules")
    suspend fun getCropsWithRules(): List<String>

    @Query("SELECT * FROM fertilizer_rules")
    suspend fun getAllRules(): List<FertilizerRuleEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRules(rules: List<FertilizerRuleEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(rules: List<FertilizerRuleEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRule(rule: FertilizerRuleEntity)
}
