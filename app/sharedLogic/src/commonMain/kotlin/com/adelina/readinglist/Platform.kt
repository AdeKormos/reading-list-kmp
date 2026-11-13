package com.adelina.readinglist

interface Platform {
    val name: String
}

expect fun getPlatform(): Platform