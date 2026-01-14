package com.example.quotevault.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.quotevault.domain.model.*
import com.example.quotevault.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class SettingsViewModel(
    private val settingsRepository: SettingsRepository,
    private val userId: String
) : ViewModel() {
    val settings = settingsRepository.getUserSettings(userId)
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserSettings(userId))
    
    fun updateDarkMode(isDark: Boolean) {
        viewModelScope.launch {
            val current = settings.value
            settingsRepository.updateSettings(current.copy(isDarkMode = isDark))
        }
    }
    
    fun updateThemeColor(color: ThemeColor) {
        viewModelScope.launch {
            val current = settings.value
            settingsRepository.updateSettings(current.copy(themeColor = color))
        }
    }
    
    fun updateFontSize(size: FontSize) {
        viewModelScope.launch {
            val current = settings.value
            settingsRepository.updateSettings(current.copy(fontSize = size))
        }
    }
    
    fun updateNotificationTime(time: String) {
        viewModelScope.launch {
            val current = settings.value
            settingsRepository.updateSettings(current.copy(notificationTime = time))
        }
    }
}
