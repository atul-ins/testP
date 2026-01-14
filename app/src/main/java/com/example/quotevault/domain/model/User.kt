package com.example.quotevault.domain.model

data class User(
    val id: String,
    val email: String,
    val name: String?,
    val avatarUrl: String?
)

data class Collection(
    val id: String,
    val userId: String,
    val name: String,
    val quoteIds: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis()
)

data class UserSettings(
    val userId: String,
    val isDarkMode: Boolean = false,
    val themeColor: ThemeColor = ThemeColor.BLUE,
    val fontSize: FontSize = FontSize.MEDIUM,
    val notificationTime: String = "09:00"
)

enum class ThemeColor {
    BLUE, PURPLE, GREEN
}

enum class FontSize(val scale: Float) {
    SMALL(0.9f), MEDIUM(1.0f), LARGE(1.1f)
}
