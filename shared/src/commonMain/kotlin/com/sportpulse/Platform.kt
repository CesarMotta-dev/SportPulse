package com.sportpulse

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform