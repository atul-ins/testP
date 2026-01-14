package com.example.quotevault.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.example.quotevault.domain.model.ThemeColor

private val BluePrimary = Color(0xFF2196F3)
private val PurplePrimary = Color(0xFF9C27B0)
private val GreenPrimary = Color(0xFF4CAF50)

private val DarkColorScheme = darkColorScheme(
    primary = BluePrimary,
    secondary = Color(0xFF03DAC5),
    tertiary = Color(0xFFEF9A9A)
)

private val LightColorScheme = lightColorScheme(
    primary = BluePrimary,
    secondary = Color(0xFF018786),
    tertiary = Color(0xFFB00020)
)

@Composable
fun QuoteVaultTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    themeColor: ThemeColor = ThemeColor.BLUE,
    content: @Composable () -> Unit
) {
    val primaryColor = when (themeColor) {
        ThemeColor.BLUE -> BluePrimary
        ThemeColor.PURPLE -> PurplePrimary
        ThemeColor.GREEN -> GreenPrimary
    }
    
    val colorScheme = if (darkTheme) {
        DarkColorScheme.copy(primary = primaryColor)
    } else {
        LightColorScheme.copy(primary = primaryColor)
    }
    
    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
