package com.selfguide.data.remote

import com.selfguide.shared.BuildConfig

actual class SupabaseConfig {
    actual val supabaseUrl: String = BuildConfig.SUPABASE_URL
    actual val supabaseAnonKey: String = BuildConfig.SUPABASE_ANON_KEY
    actual val googleWebClientId: String = BuildConfig.GOOGLE_WEB_CLIENT_ID
    actual val googlePlacesApiKey: String = BuildConfig.GOOGLE_PLACES_API_KEY
}