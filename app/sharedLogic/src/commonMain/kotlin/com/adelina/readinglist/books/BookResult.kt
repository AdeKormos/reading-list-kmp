package com.adelina.readinglist.books

sealed interface BookResult<out T> {
    data class Success<T>(val value: T) : BookResult<T>
    data class Invalid(val fields: Map<String, String>) : BookResult<Nothing>
    data class Failure(val message: String) : BookResult<Nothing>
}