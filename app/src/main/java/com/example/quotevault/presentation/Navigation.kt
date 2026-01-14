package com.example.quotevault.presentation

import androidx.compose.runtime.*
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.quotevault.presentation.auth.*
import com.example.quotevault.presentation.home.HomeScreen
import com.example.quotevault.presentation.favorites.FavoritesScreen
import com.example.quotevault.presentation.collections.CollectionsScreen
import com.example.quotevault.presentation.settings.SettingsScreen

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object SignUp : Screen("signup")
    object Home : Screen("home")
    object Favorites : Screen("favorites")
    object Collections : Screen("collections")
    object Settings : Screen("settings")
}

@Composable
fun AppNavigation(
    authViewModel: AuthViewModel,
    homeViewModel: com.example.quotevault.presentation.home.HomeViewModel,
    favoritesViewModel: com.example.quotevault.presentation.favorites.FavoritesViewModel,
    collectionsViewModel: com.example.quotevault.presentation.collections.CollectionsViewModel,
    settingsViewModel: com.example.quotevault.presentation.settings.SettingsViewModel,
    onShareQuote: (String) -> Unit
) {
    val navController = rememberNavController()
    val authState by authViewModel.state.collectAsState()
    
    val startDestination = if (authState.isAuthenticated) Screen.Home.route else Screen.Login.route
    
    NavHost(navController = navController, startDestination = startDestination) {
        composable(Screen.Login.route) {
            LoginScreen(
                viewModel = authViewModel,
                onNavigateToSignUp = { navController.navigate(Screen.SignUp.route) },
                onNavigateToForgotPassword = { /* TODO */ },
                onLoginSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }
        
        composable(Screen.SignUp.route) {
            SignUpScreen(
                viewModel = authViewModel,
                onNavigateBack = { navController.popBackStack() },
                onSignUpSuccess = {
                    navController.navigate(Screen.Home.route) {
                        popUpTo(Screen.Login.route) { inclusive = true }
                    }
                }
            )
        }
        
        composable(Screen.Home.route) {
            HomeScreen(
                viewModel = homeViewModel,
                onNavigateToFavorites = { navController.navigate(Screen.Favorites.route) },
                onNavigateToCollections = { navController.navigate(Screen.Collections.route) },
                onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                onShareQuote = onShareQuote
            )
        }
        
        composable(Screen.Favorites.route) {
            FavoritesScreen(
                viewModel = favoritesViewModel,
                onNavigateBack = { navController.popBackStack() },
                onShareQuote = onShareQuote
            )
        }
        
        composable(Screen.Collections.route) {
            CollectionsScreen(
                viewModel = collectionsViewModel,
                onNavigateBack = { navController.popBackStack() },
                onCollectionClick = { /* TODO: Navigate to collection detail */ }
            )
        }
        
        composable(Screen.Settings.route) {
            SettingsScreen(
                viewModel = settingsViewModel,
                onNavigateBack = { navController.popBackStack() },
                onSignOut = {
                    authViewModel.signOut()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}
