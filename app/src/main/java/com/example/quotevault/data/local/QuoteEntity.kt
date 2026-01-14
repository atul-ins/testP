package com.example.quotevault.data.local

import androidx.room.*
import com.example.quotevault.domain.model.QuoteCategory

@Entity(tableName = "quotes")
data class QuoteEntity(
    @PrimaryKey val id: String,
    val text: String,
    val author: String,
    val category: String,
    val isFavorite: Boolean = false,
    val syncedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "collections")
data class CollectionEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val name: String,
    val createdAt: Long
)

@Entity(
    tableName = "collection_quotes",
    primaryKeys = ["collectionId", "quoteId"],
    foreignKeys = [
        ForeignKey(entity = CollectionEntity::class, parentColumns = ["id"], childColumns = ["collectionId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(entity = QuoteEntity::class, parentColumns = ["id"], childColumns = ["quoteId"], onDelete = ForeignKey.CASCADE)
    ]
)
data class CollectionQuoteEntity(
    val collectionId: String,
    val quoteId: String
)

@Entity(tableName = "daily_quote")
data class DailyQuoteEntity(
    @PrimaryKey val date: String,
    val quoteId: String
)
