package com.example.notesapp_kmp

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform