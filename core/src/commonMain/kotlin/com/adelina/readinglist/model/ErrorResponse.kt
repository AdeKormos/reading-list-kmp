package com.adelina.readinglist.model

import kotlinx.serialization.Serializable

@Serializable
data class ErrorResponse(
    val error: String,
    val fields: Map<String, String> = emptyMap()
)
