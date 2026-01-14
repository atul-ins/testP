package com.example.quotevault.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class QuoteDto(
    val id: String,
    val text: String,
    val author: String,
    val category: String
)

@Serializable
data class FavoriteDto(
    val id: String? = null,
    @SerialName("user_id") val userId: String,
    @SerialName("quote_id") val quoteId: String,
    @SerialName("created_at") val createdAt: String? = null
)

@Serializable
data class CollectionDto(
    val id: String? = null,
    @SerialName("user_id") val userId: String,
    val name: String,
    @SerialName("created_at") val createdAt: String? = null
)

@Serializable
data class CollectionQuoteDto(
    val id: String? = null,
    @SerialName("collection_id") val collectionId: String,
    @SerialName("quote_id") val quoteId: String
)

@Serializable
data class UserSettingsDto(
    val id: String? = null,
    @SerialName("user_id") val userId: String,
    @SerialName("is_dark_mode") val isDarkMode: Boolean = false,
    @SerialName("theme_color") val themeColor: String = "BLUE",
    @SerialName("font_size") val fontSize: String = "MEDIUM",
    @SerialName("notification_time") val notificationTime: String = "09:00"
)
