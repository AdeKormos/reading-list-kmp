package com.adelina.readinglist.books

import com.adelina.readinglist.model.Book
import com.adelina.readinglist.model.BookPage
import com.adelina.readinglist.model.CreateBookRequest
import com.adelina.readinglist.model.ErrorResponse
import com.adelina.readinglist.model.validate
import com.adelina.readinglist.network.BookApi
import io.ktor.client.call.body
import io.ktor.client.plugins.ResponseException
import io.ktor.client.statement.HttpResponse
import io.ktor.http.HttpStatusCode
import kotlin.coroutines.cancellation.CancellationException

class BookRepository internal constructor(private val api: BookApi) {

    suspend fun list(cursor: Long? = null, limit: Int? = null): BookResult<BookPage> {
        return runCall {
            api.list(cursor, limit)
        }
    }

    suspend fun create(request: CreateBookRequest): BookResult<Book> {
        val errors = request.validate()
        if (errors.isNotEmpty()) {
            return BookResult.Invalid(errors)
        }

        return runCall {
            api.create(request)
        }
    }

    private suspend fun <T> runCall(block: suspend () -> T): BookResult<T> {
        return try {
            val value = block()
            BookResult.Success(value)
        } catch (e: ResponseException) {
            // The server answered with an error status: 4xx (ClientRequestException)
            // or 5xx (ServerResponseException). Both extend ResponseException.
            val fields = if (e.response.status == HttpStatusCode.UnprocessableEntity) {
                readFieldErrors(e.response)
            } else {
                null
            }
            if (fields != null) {
                BookResult.Invalid(fields)
            } else {
                BookResult.Failure("Server error (${e.response.status.value})")
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // No usable response: no connection, timeout, or a body we couldn't parse.
            BookResult.Failure("Something went wrong. Check your connection and try again.")
        }
    }

    // Reading the body can fail too (not ErrorResponse JSON, connection dropped).
    // An exception thrown inside a catch block is not caught by the catch blocks
    // next to it, so this read is guarded here and returns null on failure.
    private suspend fun readFieldErrors(response: HttpResponse): Map<String, String>? {
        return try {
            response.body<ErrorResponse>().fields
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            null
        }
    }
}