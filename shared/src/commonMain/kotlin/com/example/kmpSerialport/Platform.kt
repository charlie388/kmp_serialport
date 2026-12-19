package com.example.kmpSerialport

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform
