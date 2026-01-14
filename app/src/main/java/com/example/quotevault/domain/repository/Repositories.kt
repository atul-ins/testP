package com.example.quotevault.domain.repository

import com.example.quotevault.domain.model.*
import com.example.quotevault.domain.model.Collection as QuoteCollection
import kotlinx.coroutines.flow.Flow

interface AuthRepository {
    suspend fun signUp(email: String, password: String, name: String): Result<User>
    suspend fun signIn(email: String, password: String): Result<User>
    suspend fun signOut(): Result<Unit>
    suspend fun resetPassword(email: String): Result<Unit>
    suspend fun getCurrentUser(): User?
    fun isUserLoggedIn(): Boolean
}

interface QuoteRepository {
    fun getAllQuotes(): Flow<List<Quote>>
    fun getQuotesByCategory(category: QuoteCategory): Flow<List<Quote>>
    fun getFavoriteQuotes(): Flow<List<Quote>>
    fun searchQuotes(query: String): Flow<List<Quote>>
    suspend fun getQuoteById(id: String): Quote?
    suspend fun toggleFavorite(quoteId: String, isFavorite: Boolean): Result<Unit>
    suspend fun syncQuotes(): Result<Unit>
    suspend fun getDailyQuote(): Quote?
}

interface CollectionRepository {
    fun getCollections(userId: String): Flow<List<QuoteCollection>>
    fun getQuotesInCollection(collectionId: String): Flow<List<Quote>>
    suspend fun createCollection(userId: String, name: String): Result<QuoteCollection>
    suspend fun deleteCollection(collectionId: String): Result<Unit>
    suspend fun addQuoteToCollection(collectionId: String, quoteId: String): Result<Unit>
    suspend fun removeQuoteFromCollection(collectionId: String, quoteId: String): Result<Unit>
}

interface SettingsRepository {
    fun getUserSettings(userId: String): Flow<UserSettings>
    suspend fun updateSettings(settings: UserSettings): Result<Unit>
}
