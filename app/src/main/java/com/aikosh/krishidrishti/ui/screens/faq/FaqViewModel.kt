package com.aikosh.krishidrishti.ui.screens.faq

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.aikosh.krishidrishti.domain.model.FaqItem
import com.aikosh.krishidrishti.domain.usecase.SearchFaqUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class FaqViewModel @Inject constructor(
    private val searchFaqUseCase: SearchFaqUseCase
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _faqItems = MutableStateFlow<List<FaqItem>>(emptyList())
    val faqItems: StateFlow<List<FaqItem>> = _faqItems.asStateFlow()

    init {
        loadFaqs()
    }

    private fun loadFaqs() {
        viewModelScope.launch {
            _faqItems.value = searchFaqUseCase("")
        }
    }

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
        viewModelScope.launch {
            _faqItems.value = searchFaqUseCase(query)
        }
    }
}
