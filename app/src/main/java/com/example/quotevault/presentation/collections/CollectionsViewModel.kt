package com.example.quotevault.presentation.collections

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quotevault.domain.model.Collection as QuoteCollection
import com.example.quotevault.domain.repository.CollectionRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

data class CollectionsState(
    val collections: List<QuoteCollection> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

class CollectionsViewModel(
    private val collectionRepository: CollectionRepository,
    private val userId: String
) : ViewModel() {
    private val _state = MutableStateFlow(CollectionsState())
    val state = _state.asStateFlow()
    
    init {
        loadCollections()
    }
    
    private fun loadCollections() {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true) }
            collectionRepository.getCollections(userId).collect { collections ->
                _state.update { it.copy(collections = collections, isLoading = false) }
            }
        }
    }
    
    fun createCollection(name: String) {
        viewModelScope.launch {
            collectionRepository.createCollection(userId, name)
                .onFailure { e ->
                    _state.update { it.copy(error = e.message) }
                }
        }
    }
    
    fun deleteCollection(collectionId: String) {
        viewModelScope.launch {
            collectionRepository.deleteCollection(collectionId)
        }
    }
}
