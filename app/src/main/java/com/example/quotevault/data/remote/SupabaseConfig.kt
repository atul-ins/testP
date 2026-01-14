package com.example.quotevault.data.remote

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime

object SupabaseConfig {
    private const val SUPABASE_URL = "https://voxhgyaecdablugfnedx.supabase.co"
    private const val SUPABASE_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6InZveGhneWFlY2RhYmx1Z2ZuZWR4Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3NjgzODQ1OTMsImV4cCI6MjA4Mzk2MDU5M30.h9WMqfdejhDQgC_tUe5-du9SmsG0UzJ6rEnWOg8l8NQ"
    
    val client: SupabaseClient by lazy {
        createSupabaseClient(
            supabaseUrl = SUPABASE_URL,
            supabaseKey = SUPABASE_KEY
        ) {
            install(Auth)
            install(Postgrest)
            install(Realtime)
        }
    }
}
