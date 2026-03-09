package com.aikosh.krishidrishti.data.local.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.aikosh.krishidrishti.data.local.db.entity.SoilTestEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SoilTestDao {
    @Query("SELECT * FROM soil_tests ORDER BY timestamp DESC")
    fun getAllTests(): Flow<List<SoilTestEntity>>

    @Query("SELECT * FROM soil_tests WHERE id = :id")
    suspend fun getTestById(id: Long): SoilTestEntity?

    @Query("SELECT * FROM soil_tests WHERE fieldName = :fieldName ORDER BY timestamp DESC")
    fun getTestsByField(fieldName: String): Flow<List<SoilTestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTest(test: SoilTestEntity): Long

    @Delete
    suspend fun deleteTest(test: SoilTestEntity)

    @Query("SELECT COUNT(*) FROM soil_tests")
    fun getTestCount(): Flow<Int>

    @Query("SELECT AVG(healthScore) FROM soil_tests WHERE fieldName = :fieldName")
    suspend fun getAvgHealthScore(fieldName: String): Float?
}
