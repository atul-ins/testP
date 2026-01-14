package com.example.quotevault.widget

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.*
import androidx.glance.action.clickable
import androidx.glance.appwidget.*
import androidx.glance.layout.*
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import androidx.glance.unit.ColorProvider
import com.example.quotevault.data.local.QuoteDatabase
import com.example.quotevault.data.repository.QuoteRepositoryImpl
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class QuoteWidget : GlanceAppWidget() {
    
    override suspend fun provideGlance(context: Context, id: GlanceId) {
        provideContent {
            QuoteWidgetContent(context)
        }
    }
    
    @Composable
    private fun QuoteWidgetContent(context: Context) {
        val database = QuoteDatabase.getDatabase(context)
        val repository = QuoteRepositoryImpl(database.quoteDao(), database.dailyQuoteDao())
        
        var quoteText = "Loading..."
        var author = ""
        
        // Note: In production, use proper state management
        // This is simplified for the assignment
        
        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .padding(16.dp)
                .background(ColorProvider(androidx.compose.ui.graphics.Color.White))
                .cornerRadius(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Quote of the Day",
                style = TextStyle(
                    fontSize = 14.sp
                )
            )
            
            Spacer(modifier = GlanceModifier.height(8.dp))
            
            Text(
                text = "\"$quoteText\"",
                style = TextStyle(fontSize = 16.sp)
            )
            
            Spacer(modifier = GlanceModifier.height(8.dp))
            
            Text(
                text = "— $author",
                style = TextStyle(fontSize = 12.sp)
            )
        }
    }
}

class QuoteWidgetReceiver : GlanceAppWidgetReceiver() {
    override val glanceAppWidget: GlanceAppWidget = QuoteWidget()
}
