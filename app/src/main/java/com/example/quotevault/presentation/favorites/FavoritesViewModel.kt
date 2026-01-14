package com.example.quotevault.presentation.favorites

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quotevault.domain.model.Quote
import com.example.quotevault.domain.repository.QuoteRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class FavoritesState(
    val favorites: List<Quote> = emptyList(),
    val isLoading: Boolean = false
)

class FavoritesViewModel(private val quoteRepository: QuoteRepository) : ViewModel() {
    private val _state = MutableStateFlow(FavoritesState())
    val state = _state.asStateFlow()
    
    init {
        loadFavorites()
    }
    
    private fun loadFavorites() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            quoteRepository.getFavoriteQuotes().collect { favorites ->
                _state.update { it.copy(favorites = favorites, isLoading = false) }
            }
        }
    }
    
    fun removeFavorite(quoteId: String) {
        viewModelScope.launch {
            quoteRepository.toggleFavorite(quoteId, false)
        }
    }
}
