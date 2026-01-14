package com.example.quotevault.data.repository

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.example.quotevault.data.remote.*
import com.example.quotevault.domain.model.*
import com.example.quotevault.domain.repository.SettingsRepository
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.*

private val Context.dataStore by preferencesDataStore("settings")

class SettingsRepositoryImpl(private val context: Context) : SettingsRepository {
    private val supabase = SupabaseConfig.client
    
    private object Keys {
        val IS_DARK_MODE = booleanPreferencesKey("is_dark_mode")
        val THEME_COLOR = stringPreferencesKey("theme_color")
        val FONT_SIZE = stringPreferencesKey("font_size")
        val NOTIFICATION_TIME = stringPreferencesKey("notification_time")
    }
    
    override fun getUserSettings(userId: String): Flow<UserSettings> {
        return context.dataStore.data.map { prefs ->
            UserSettings(
                userId = userId,
                isDarkMode = prefs[Keys.IS_DARK_MODE] ?: false,
                themeColor = ThemeColor.valueOf(prefs[Keys.THEME_COLOR] ?: "BLUE"),
                fontSize = FontSize.valueOf(prefs[Keys.FONT_SIZE] ?: "MEDIUM"),
                notificationTime = prefs[Keys.NOTIFICATION_TIME] ?: "09:00"
            )
        }
    }
    
    override suspend fun updateSettings(settings: UserSettings): Result<Unit> {
        return try {
            context.dataStore.edit { prefs ->
                prefs[Keys.IS_DARK_MODE] = settings.isDarkMode
                prefs[Keys.THEME_COLOR] = settings.themeColor.name
                prefs[Keys.FONT_SIZE] = settings.fontSize.name
                prefs[Keys.NOTIFICATION_TIME] = settings.notificationTime
            }
            
            supabase.from("user_settings").upsert(
                UserSettingsDto(
                    userId = settings.userId,
                    isDarkMode = settings.isDarkMode,
                    themeColor = settings.themeColor.name,
                    fontSize = settings.fontSize.name,
                    notificationTime = settings.notificationTime
                )
            )
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
