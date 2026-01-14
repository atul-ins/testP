package com.example.quotevault.presentation.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quotevault.domain.model.*
import com.example.quotevault.domain.repository.QuoteRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class HomeState(
    val quotes: List<Quote> = emptyList(),
    val dailyQuote: Quote? = null,
    val selectedCategory: QuoteCategory? = null,
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val error: String? = null
)

class HomeViewModel(private val quoteRepository: QuoteRepository) : ViewModel() {
    private val _state = MutableStateFlow(HomeState())
    val state = _state.asStateFlow()
    
    init {
        loadQuotes()
        loadDailyQuote()
    }
    
    private fun loadQuotes() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            quoteRepository.syncQuotes()
            
            quoteRepository.getAllQuotes().collect { quotes ->
                _state.update { it.copy(quotes = quotes, isLoading = false) }
            }
        }
    }
    
    private fun loadDailyQuote() {
        viewModelScope.launch {
            val dailyQuote = quoteRepository.getDailyQuote()
            _state.update { it.copy(dailyQuote = dailyQuote) }
        }
    }
    
    fun selectCategory(category: QuoteCategory?) {
        viewModelScope.launch {
            _state.update { it.copy(selectedCategory = category, searchQuery = "") }
            if (category == null) {
                quoteRepository.getAllQuotes().collect { quotes ->
                    _state.update { it.copy(quotes = quotes) }
                }
            } else {
                quoteRepository.getQuotesByCategory(category).collect { quotes ->
                    _state.update { it.copy(quotes = quotes) }
                }
            }
        }
    }
    
    fun searchQuotes(query: String) {
        viewModelScope.launch {
            _state.update { it.copy(searchQuery = query, selectedCategory = null) }
            if (query.isBlank()) {
                quoteRepository.getAllQuotes().collect { quotes ->
                    _state.update { it.copy(quotes = quotes) }
                }
            } else {
                quoteRepository.searchQuotes(query).collect { quotes ->
                    _state.update { it.copy(quotes = quotes) }
                }
            }
        }
    }
    
    fun toggleFavorite(quoteId: String, isFavorite: Boolean) {
        viewModelScope.launch {
            quoteRepository.toggleFavorite(quoteId, isFavorite)
        }
    }
    
    fun refresh() {
        loadQuotes()
        loadDailyQuote()
    }
}
