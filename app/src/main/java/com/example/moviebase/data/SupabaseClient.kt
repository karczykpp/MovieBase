package com.example.moviebase.data

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.postgrest.Postgrest

private const val SUPABASE_URL = "https://joljlhaosqyzrmpsqpjg.supabase.co"
private const val SUPABASE_KEY = "sb_publishable_F6jPLYPOQENG2Yv5U_C22w_urkAsXzr"

val supabase = createSupabaseClient(
    supabaseUrl = SUPABASE_URL,
    supabaseKey = SUPABASE_KEY
) {
    install(Auth)
    install(Postgrest)
}