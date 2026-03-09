package com.aikosh.krishidrishti.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.aikosh.krishidrishti.data.local.db.entity.DiseaseEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DiseaseDao {
    @Query("SELECT * FROM diseases WHERE id = :diseaseId")
    suspend fun getDiseaseById(diseaseId: String): DiseaseEntity?

    @Query("SELECT * FROM diseases WHERE cropId = :cropId")
    fun getDiseasesByCrop(cropId: String): Flow<List<DiseaseEntity>>

    @Query("SELECT * FROM diseases")
    fun getAllDiseases(): Flow<List<DiseaseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDiseases(diseases: List<DiseaseEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(diseases: List<DiseaseEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDisease(disease: DiseaseEntity)
}
