package com.selfguide.data.remote

expect class SupabaseConfig {
    val supabaseUrl: String
    val supabaseAnonKey: String
    val googleWebClientId: String
    val googlePlacesApiKey: String

    constructor()
}