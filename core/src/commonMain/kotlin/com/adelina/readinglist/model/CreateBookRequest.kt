package com.adelina.readinglist.model

import kotlinx.serialization.Serializable

@Serializable
data class CreateBookRequest(
    val title: String,
    val author: String,
    val status: BookStatus = BookStatus.TO_READ,
    val notes: String? = null
)
