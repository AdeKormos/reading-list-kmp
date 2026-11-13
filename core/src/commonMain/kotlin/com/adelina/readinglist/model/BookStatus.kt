package com.adelina.readinglist.model

import kotlinx.serialization.Serializable

@Serializable
enum class BookStatus {
    TO_READ, READING, FINISHED
}