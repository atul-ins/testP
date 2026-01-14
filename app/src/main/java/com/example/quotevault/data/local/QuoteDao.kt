package com.example.quotevault.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface QuoteDao {
    @Query("SELECT * FROM quotes ORDER BY syncedAt DESC")
    fun getAllQuotes(): Flow<List<QuoteEntity>>
    
    @Query("SELECT * FROM quotes WHERE category = :category ORDER BY syncedAt DESC")
    fun getQuotesByCategory(category: String): Flow<List<QuoteEntity>>
    
    @Query("SELECT * FROM quotes WHERE isFavorite = 1 ORDER BY syncedAt DESC")
    fun getFavoriteQuotes(): Flow<List<QuoteEntity>>
    
    @Query("SELECT * FROM quotes WHERE text LIKE '%' || :query || '%' OR author LIKE '%' || :query || '%'")
    fun searchQuotes(query: String): Flow<List<QuoteEntity>>
    
    @Query("SELECT * FROM quotes WHERE id = :id")
    suspend fun getQuoteById(id: String): QuoteEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuotes(quotes: List<QuoteEntity>)
    
    @Update
    suspend fun updateQuote(quote: QuoteEntity)
    
    @Query("UPDATE quotes SET isFavorite = :isFavorite WHERE id = :quoteId")
    suspend fun updateFavoriteStatus(quoteId: String, isFavorite: Boolean)
}

@Dao
interface CollectionDao {
    @Query("SELECT * FROM collections WHERE userId = :userId ORDER BY createdAt DESC")
    fun getCollections(userId: String): Flow<List<CollectionEntity>>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCollection(collection: CollectionEntity)
    
    @Delete
    suspend fun deleteCollection(collection: CollectionEntity)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun addQuoteToCollection(collectionQuote: CollectionQuoteEntity)
    
    @Delete
    suspend fun removeQuoteFromCollection(collectionQuote: CollectionQuoteEntity)
    
    @Query("SELECT q.* FROM quotes q INNER JOIN collection_quotes cq ON q.id = cq.quoteId WHERE cq.collectionId = :collectionId")
    fun getQuotesInCollection(collectionId: String): Flow<List<QuoteEntity>>
}

@Dao
interface DailyQuoteDao {
    @Query("SELECT * FROM daily_quote WHERE date = :date")
    suspend fun getDailyQuote(date: String): DailyQuoteEntity?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDailyQuote(dailyQuote: DailyQuoteEntity)
}
