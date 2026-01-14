package com.example.quotevault.data.repository

import com.example.quotevault.data.local.*
import com.example.quotevault.data.remote.*
import com.example.quotevault.domain.model.*
import com.example.quotevault.domain.repository.QuoteRepository
import io.github.jan.supabase.gotrue.auth
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.*
import java.time.LocalDate

class QuoteRepositoryImpl(
    private val quoteDao: QuoteDao,
    private val dailyQuoteDao: DailyQuoteDao
) : QuoteRepository {
    private val supabase = SupabaseConfig.client
    
    override fun getAllQuotes(): Flow<List<Quote>> {
        return quoteDao.getAllQuotes().map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    override fun getQuotesByCategory(category: QuoteCategory): Flow<List<Quote>> {
        return quoteDao.getQuotesByCategory(category.name).map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    override fun getFavoriteQuotes(): Flow<List<Quote>> {
        return quoteDao.getFavoriteQuotes().map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    override fun searchQuotes(query: String): Flow<List<Quote>> {
        return quoteDao.searchQuotes(query).map { entities ->
            entities.map { it.toDomain() }
        }
    }
    
    override suspend fun getQuoteById(id: String): Quote? {
        return quoteDao.getQuoteById(id)?.toDomain()
    }
    
    override suspend fun toggleFavorite(quoteId: String, isFavorite: Boolean): Result<Unit> {
        return try {
            quoteDao.updateFavoriteStatus(quoteId, isFavorite)
            val userId = supabase.auth.currentUserOrNull()?.id
            if (userId != null) {
                if (isFavorite) {
                    supabase.from("favorites").insert(FavoriteDto(userId = userId, quoteId = quoteId))
                } else {
                    supabase.from("favorites").delete {
                        filter { 
                            eq("user_id", userId)
                            eq("quote_id", quoteId)
                        }
                    }
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun syncQuotes(): Result<Unit> {
        return try {
            val quotes = supabase.from("quotes").select().decodeList<QuoteDto>()
            val entities = quotes.map { QuoteEntity(it.id, it.text, it.author, it.category, false) }
            quoteDao.insertQuotes(entities)
            
            val userId = supabase.auth.currentUserOrNull()?.id
            if (userId != null) {
                val favorites = supabase.from("favorites").select {
                    filter { eq("user_id", userId) }
                }.decodeList<FavoriteDto>()
                favorites.forEach { fav ->
                    quoteDao.updateFavoriteStatus(fav.quoteId, true)
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun getDailyQuote(): Quote? {
        val today = LocalDate.now().toString()
        val dailyQuote = dailyQuoteDao.getDailyQuote(today)
        
        return if (dailyQuote != null) {
            quoteDao.getQuoteById(dailyQuote.quoteId)?.toDomain()
        } else {
            val allQuotes = quoteDao.getAllQuotes().first()
            if (allQuotes.isNotEmpty()) {
                val randomQuote = allQuotes.random()
                dailyQuoteDao.insertDailyQuote(DailyQuoteEntity(today, randomQuote.id))
                randomQuote.toDomain()
            } else null
        }
    }
    
    private fun QuoteEntity.toDomain() = Quote(
        id = id,
        text = text,
        author = author,
        category = QuoteCategory.valueOf(category),
        isFavorite = isFavorite
    )
}
