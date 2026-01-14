package com.example.quotevault

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.*
import androidx.lifecycle.lifecycleScope
import com.example.quotevault.data.local.QuoteDatabase
import com.example.quotevault.data.repository.*
import com.example.quotevault.presentation.*
import com.example.quotevault.presentation.auth.AuthViewModel
import com.example.quotevault.presentation.collections.CollectionsViewModel
import com.example.quotevault.presentation.favorites.FavoritesViewModel
import com.example.quotevault.presentation.home.HomeViewModel
import com.example.quotevault.presentation.settings.SettingsViewModel
import com.example.quotevault.presentation.theme.QuoteVaultTheme
import com.example.quotevault.worker.DailyQuoteWorker
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    
    private lateinit var authViewModel: AuthViewModel
    private lateinit var homeViewModel: HomeViewModel
    private lateinit var favoritesViewModel: FavoritesViewModel
    private lateinit var collectionsViewModel: CollectionsViewModel
    private lateinit var settingsViewModel: SettingsViewModel
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        val database = QuoteDatabase.getDatabase(this)
        val authRepository = AuthRepositoryImpl()
        val quoteRepository = QuoteRepositoryImpl(database.quoteDao(), database.dailyQuoteDao())
        val collectionRepository = CollectionRepositoryImpl(database.collectionDao(), database.quoteDao())
        val settingsRepository = SettingsRepositoryImpl(this)
        
        authViewModel = AuthViewModel(authRepository)
        homeViewModel = HomeViewModel(quoteRepository)
        favoritesViewModel = FavoritesViewModel(quoteRepository)
        collectionsViewModel = CollectionsViewModel(collectionRepository, "temp_user")
        settingsViewModel = SettingsViewModel(settingsRepository, "temp_user")
        
        DailyQuoteWorker.schedule(this, 9, 0)
        
        setContent {
            val settings by settingsViewModel.settings.collectAsState()
            
            QuoteVaultTheme(
                darkTheme = settings.isDarkMode,
                themeColor = settings.themeColor
            ) {
                AppNavigation(
                    authViewModel = authViewModel,
                    homeViewModel = homeViewModel,
                    favoritesViewModel = favoritesViewModel,
                    collectionsViewModel = collectionsViewModel,
                    settingsViewModel = settingsViewModel,
                    onShareQuote = { quoteId -> shareQuote(quoteId) }
                )
            }
        }
    }
    
    private fun shareQuote(quoteId: String) {
        val shareIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, "Check out this quote from QuoteVault!")
        }
        startActivity(Intent.createChooser(shareIntent, "Share Quote"))
    }
}
