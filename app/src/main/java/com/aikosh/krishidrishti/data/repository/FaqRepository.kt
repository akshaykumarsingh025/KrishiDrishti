package com.aikosh.krishidrishti.data.repository

import com.aikosh.krishidrishti.data.local.db.dao.FaqDao
import com.aikosh.krishidrishti.data.local.db.entity.FaqEntity
import com.aikosh.krishidrishti.domain.model.FaqItem
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FaqRepository @Inject constructor(
    private val faqDao: FaqDao
) {
    suspend fun searchFaq(query: String): List<FaqItem> {
        return faqDao.searchFaq(query).map { it.toDomainModel() }
    }

    suspend fun getFaqByCategory(category: String): List<FaqItem> {
        return faqDao.getFaqByCategory(category).map { it.toDomainModel() }
    }

    suspend fun getAllFaq(): List<FaqItem> {
        return faqDao.getAllFaq().map { it.toDomainModel() }
    }

    suspend fun insertFaq(faqList: List<FaqItem>) {
        faqDao.insertFaq(faqList.map { it.toEntity() })
    }

    private fun FaqEntity.toDomainModel(): FaqItem {
        return FaqItem(
            id = id,
            questionEn = questionEn,
            questionHi = questionHi,
            answerEn = answerEn,
            answerHi = answerHi,
            category = category,
            cropRelated = cropRelated,
            source = source
        )
    }

    private fun FaqItem.toEntity(): FaqEntity {
        return FaqEntity(
            id = id,
            questionEn = questionEn,
            questionHi = questionHi,
            answerEn = answerEn,
            answerHi = answerHi,
            category = category,
            cropRelated = cropRelated,
            source = source
        )
    }
}
