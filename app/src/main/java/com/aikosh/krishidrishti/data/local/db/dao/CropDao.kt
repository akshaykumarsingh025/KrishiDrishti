package com.aikosh.krishidrishti.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.aikosh.krishidrishti.data.local.db.entity.CropEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface CropDao {
    @Query("SELECT * FROM crops")
    fun getAllCrops(): Flow<List<CropEntity>>

    @Query("SELECT * FROM crops WHERE id = :id")
    suspend fun getCropById(id: String): CropEntity?

    @Query("SELECT * FROM crops WHERE nameEn LIKE '%' || :query || '%' OR nameHi LIKE '%' || :query || '%'")
    suspend fun searchCrops(query: String): List<CropEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCrops(crops: List<CropEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(crops: List<CropEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCrop(crop: CropEntity)
}
