package com.aikosh.krishidrishti.domain.usecase

import com.aikosh.krishidrishti.data.repository.FaqRepository
import com.aikosh.krishidrishti.domain.model.FaqItem
import javax.inject.Inject

class SearchFaqUseCase @Inject constructor(
    private val faqRepository: FaqRepository
) {
    suspend operator fun invoke(query: String): List<FaqItem> {
        return if (query.isBlank()) {
            faqRepository.getAllFaq()
        } else {
            faqRepository.searchFaq(query)
        }
    }

    suspend fun getByCategory(category: String): List<FaqItem> {
        return faqRepository.getFaqByCategory(category)
    }
}
