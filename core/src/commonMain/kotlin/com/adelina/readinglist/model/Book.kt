package com.adelina.readinglist.model

import kotlinx.serialization.Serializable

@Serializable
data class Book(
    val id: Long,
    val title: String,
    val author: String,
    val status: BookStatus,
    val notes: String? = null
)
