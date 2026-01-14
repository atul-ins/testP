package com.example.quotevault.presentation.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.quotevault.domain.model.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    onNavigateBack: () -> Unit,
    onSignOut: () -> Unit
) {
    val settings by viewModel.settings.collectAsState()
    
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Filled.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                Text("Appearance", style = MaterialTheme.typography.titleMedium)
            }
            
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Dark Mode")
                    Switch(
                        checked = settings.isDarkMode,
                        onCheckedChange = { viewModel.updateDarkMode(it) }
                    )
                }
            }
            
            item {
                Column {
                    Text("Theme Color", style = MaterialTheme.typography.bodyLarge)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ThemeColor.entries.forEach { color ->
                            FilterChip(
                                selected = settings.themeColor == color,
                                onClick = { viewModel.updateThemeColor(color) },
                                label = { Text(color.name) }
                            )
                        }
                    }
                }
            }
            
            item {
                Column {
                    Text("Font Size", style = MaterialTheme.typography.bodyLarge)
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FontSize.entries.forEach { size ->
                            FilterChip(
                                selected = settings.fontSize == size,
                                onClick = { viewModel.updateFontSize(size) },
                                label = { Text(size.name) }
                            )
                        }
                    }
                }
            }
            
            item {
                Divider()
            }
            
            item {
                Text("Notifications", style = MaterialTheme.typography.titleMedium)
            }
            
            item {
                OutlinedTextField(
                    value = settings.notificationTime,
                    onValueChange = { viewModel.updateNotificationTime(it) },
                    label = { Text("Daily Quote Time (HH:MM)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
            
            item {
                Divider()
            }
            
            item {
                Button(
                    onClick = onSignOut,
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Sign Out")
                }
            }
        }
    }
}
