package com.aikosh.krishidrishti.data.local.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.aikosh.krishidrishti.data.local.db.entity.FaqEntity

@Dao
interface FaqDao {
    @Query("""
        SELECT * FROM faq 
        WHERE questionEn LIKE '%' || :query || '%' 
        OR answerEn LIKE '%' || :query || '%'
        OR questionHi LIKE '%' || :query || '%'
        LIMIT 20
    """)
    suspend fun searchFaq(query: String): List<FaqEntity>

    @Query("SELECT * FROM faq WHERE category = :category LIMIT 20")
    suspend fun getFaqByCategory(category: String): List<FaqEntity>

    @Query("SELECT * FROM faq LIMIT 50")
    suspend fun getAllFaq(): List<FaqEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFaq(faqList: List<FaqEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(faqList: List<FaqEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFaq(faq: FaqEntity)
}
