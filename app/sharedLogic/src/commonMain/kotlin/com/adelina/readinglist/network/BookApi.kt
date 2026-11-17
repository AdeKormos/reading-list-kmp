package com.adelina.readinglist.network

import com.adelina.readinglist.model.Book
import com.adelina.readinglist.model.BookPage
import com.adelina.readinglist.model.CreateBookRequest
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.request.get
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.contentType
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json


internal fun createHttpClient(): HttpClient = HttpClient {
    expectSuccess = true
    install(ContentNegotiation) {
        json(Json { ignoreUnknownKeys = true })
    }

}

internal class BookApi(private val client: HttpClient, private val baseUrl: String) {

    suspend fun list(cursor: Long? = null, limit: Int? = null): BookPage {
        val response = client.get("$baseUrl/books") {
            parameter("cursor", cursor)
            parameter("limit", limit)
        }
        return response.body()
    }

    suspend fun create(request: CreateBookRequest): Book {
        val response = client.post("$baseUrl/books") {
            contentType(ContentType.Application.Json)
            setBody(request)
        }
        return response.body()
    }
}