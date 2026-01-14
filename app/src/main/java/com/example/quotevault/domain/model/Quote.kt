package com.example.quotevault.domain.model

data class Quote(
    val id: String,
    val text: String,
    val author: String,
    val category: QuoteCategory,
    val isFavorite: Boolean = false
)

enum class QuoteCategory {
    MOTIVATION, LOVE, SUCCESS, WISDOM, HUMOR
}
