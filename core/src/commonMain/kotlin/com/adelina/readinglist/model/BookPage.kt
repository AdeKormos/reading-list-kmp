package com.adelina.readinglist.model

import kotlinx.serialization.Serializable

@Serializable
data class BookPage(
    val items: List<Book>,
    val nextCursor: Long? = null
)
