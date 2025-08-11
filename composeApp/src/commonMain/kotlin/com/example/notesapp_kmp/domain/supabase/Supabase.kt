package com.example.notesapp_kmp.domain.supabase

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.logging.LogLevel
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime

object Supabase {

    lateinit var client: SupabaseClient

    fun init(){
        client = createSupabaseClient(
            supabaseUrl = "https://wzsejojzhwdxamctnldg.supabase.co",
            supabaseKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Ind6c2Vqb2p6aHdkeGFtY3RubGRnIiwicm9sZSI6ImFub24iLCJpYXQiOjE3NTQ3NDYxMjksImV4cCI6MjA3MDMyMjEyOX0.Pl8313SHP-zIup4oGirc--d-tso790u5VDa5LITCtd4"
        ){
            defaultLogLevel = LogLevel.DEBUG

            install(Auth)
            install(Postgrest)
            install(Realtime)
        }
    }
}