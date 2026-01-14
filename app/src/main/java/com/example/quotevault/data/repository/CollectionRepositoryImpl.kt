package com.example.quotevault.data.repository

import com.example.quotevault.data.local.*
import com.example.quotevault.data.remote.*
import com.example.quotevault.domain.model.*
import com.example.quotevault.domain.model.Collection as QuoteCollection
import com.example.quotevault.domain.repository.CollectionRepository
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.*
import java.util.UUID

class CollectionRepositoryImpl(
    private val collectionDao: CollectionDao,
    private val quoteDao: QuoteDao
) : CollectionRepository {
    private val supabase = SupabaseConfig.client
    
    override fun getCollections(userId: String): Flow<List<QuoteCollection>> {
        return collectionDao.getCollections(userId).map { entities ->
            entities.map { entity ->
                val quotes = collectionDao.getQuotesInCollection(entity.id).first()
                QuoteCollection(
                    id = entity.id,
                    userId = entity.userId,
                    name = entity.name,
                    quoteIds = quotes.map { it.id },
                    createdAt = entity.createdAt
                )
            }
        }
    }
    
    override fun getQuotesInCollection(collectionId: String): Flow<List<Quote>> {
        return collectionDao.getQuotesInCollection(collectionId).map { entities ->
            entities.map { Quote(it.id, it.text, it.author, QuoteCategory.valueOf(it.category), it.isFavorite) }
        }
    }
    
    override suspend fun createCollection(userId: String, name: String): Result<QuoteCollection> {
        return try {
            val id = UUID.randomUUID().toString()
            val now = System.currentTimeMillis()
            val entity = CollectionEntity(id, userId, name, now)
            collectionDao.insertCollection(entity)
            
            supabase.from("collections").insert(CollectionDto(id, userId, name))
            
            Result.success(QuoteCollection(id, userId, name, emptyList(), now))
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun deleteCollection(collectionId: String): Result<Unit> {
        return try {
            val collection = collectionDao.getCollections("").first().find { it.id == collectionId }
            if (collection != null) {
                collectionDao.deleteCollection(collection)
                supabase.from("collections").delete { filter { eq("id", collectionId) } }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun addQuoteToCollection(collectionId: String, quoteId: String): Result<Unit> {
        return try {
            collectionDao.addQuoteToCollection(CollectionQuoteEntity(collectionId, quoteId))
            supabase.from("collection_quotes").insert(CollectionQuoteDto(collectionId = collectionId, quoteId = quoteId))
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    override suspend fun removeQuoteFromCollection(collectionId: String, quoteId: String): Result<Unit> {
        return try {
            collectionDao.removeQuoteFromCollection(CollectionQuoteEntity(collectionId, quoteId))
            supabase.from("collection_quotes").delete {
                filter { eq("collection_id", collectionId); eq("quote_id", quoteId) }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
