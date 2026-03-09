package com.aikosh.krishidrishti.domain.model

data class FaqItem(
    val id: Long = 0,
    val questionEn: String,
    val questionHi: String,
    val answerEn: String,
    val answerHi: String,
    val category: String,
    val cropRelated: String? = null,
    val source: String = "KCC"
) {
    fun getQuestion(languageCode: String): String {
        return when (languageCode) {
            "hi" -> questionHi
            else -> questionEn
        }
    }
    
    fun getAnswer(languageCode: String): String {
        return when (languageCode) {
            "hi" -> answerHi
            else -> answerEn
        }
    }
}
