package com.adelina.readinglist.books

import com.adelina.readinglist.model.Book
import com.adelina.readinglist.model.BookPage
import com.adelina.readinglist.model.CreateBookRequest
import com.adelina.readinglist.network.BookApi
import com.adelina.readinglist.network.createHttpClient
import kotlinx.coroutines.runBlocking
import kotlin.test.Ignore
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertIs
import kotlin.test.assertTrue

// Integration check against the real server, not a unit test.
// Needs the server running locally first: ./gradlew :server:bootRun
// Runs on the desktop JVM (host test), so localhost reaches the Mac directly.
@Ignore("Needs a running server: ./gradlew :server:bootRun")
class BookRepositoryServerTest {

    private val repository = BookRepository(BookApi(createHttpClient(), "http://localhost:8080"))

    @Test
    fun `create with a valid request returns Success with the saved book`() {
        runBlocking {
            val result = repository.create(CreateBookRequest(title = "Dune", author = "Frank Herbert"))

            val success = assertIs<BookResult.Success<Book>>(result)
            assertTrue(success.value.id > 0)
            assertEquals("Dune", success.value.title)
        }
    }

    @Test
    fun `list with a limit the server rejects returns Invalid with the limit field`() {
        runBlocking {
            // The repository doesn't validate limit locally, so this really reaches the
            // server and comes back as a 422 with an ErrorResponse body.
            val result = repository.list(limit = 0)

            val invalid = assertIs<BookResult.Invalid>(result)
            assertEquals(setOf("limit"), invalid.fields.keys)
        }
    }

    @Test
    fun `list returns Success with at least one book`() {
        runBlocking {
            // Create a book first: tests run in no guaranteed order, so this test
            // must not rely on another test having created one.
            repository.create(CreateBookRequest(title = "Dune", author = "Frank Herbert"))

            val result = repository.list()

            val success = assertIs<BookResult.Success<BookPage>>(result)
            assertTrue(success.value.items.isNotEmpty())
        }
    }

    @Test
    fun `list returns Failure when the server can't be reached`() {
        // Nothing listens on port 1, so the connection is refused.
        val unreachableRepository = BookRepository(BookApi(createHttpClient(), "http://localhost:1"))

        runBlocking {
            val result = unreachableRepository.list()

            assertIs<BookResult.Failure>(result)
        }
    }
}
