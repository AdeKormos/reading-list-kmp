package com.adelina.readinglist.books

import com.adelina.readinglist.error.ValidationException
import com.adelina.readinglist.model.BookStatus
import com.adelina.readinglist.model.CreateBookRequest
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest

// @DataJpaTest only creates JPA beans (repositories), not @Service classes,
// so the service is built by hand around the real repository and H2 database.
// That's easy because BookService uses constructor injection: it's just a class.
// Its @Transactional annotations are inactive here (no Spring proxy), which is fine:
// @DataJpaTest already runs each test in a transaction that is rolled back afterwards.
@DataJpaTest
class BookServiceTest(
    @Autowired private val repository: BookRepository,
) {
    private val service = BookService(repository)

    @Test
    fun `create saves the book and returns it with an id and default status`() {
        val created = service.create(CreateBookRequest(title = "Dune", author = "Frank Herbert"))

        assertThat(created.id).isPositive()
        assertThat(created.title).isEqualTo("Dune")
        assertThat(created.author).isEqualTo("Frank Herbert")
        assertThat(created.status).isEqualTo(BookStatus.TO_READ)
        assertThat(repository.count()).isEqualTo(1)
    }

    @Test
    fun `create rejects invalid requests and saves nothing`() {
        val request = CreateBookRequest(title = "", author = "Frank Herbert")

        // The service signals invalid input by throwing, not by returning errors.
        assertThatThrownBy { service.create(request) }
            .isInstanceOf(ValidationException::class.java)
            .satisfies({ e -> assertThat((e as ValidationException).fields).containsOnlyKeys("title") })
        assertThat(repository.count()).isZero()
    }

    @Test
    fun `list walks through every page in order without skipping or repeating`() {
        saveBooks(5)

        // Follow nextCursor exactly like a client would, until the last page.
        val pages = mutableListOf<List<String>>()
        var cursor: Long? = null
        do {
            val page = service.list(cursor = cursor, limit = 2)
            pages += page.items.map { it.title }
            cursor = page.nextCursor
        } while (cursor != null)

        // Ids are not hardcoded: H2 doesn't reset its id counter when a test rolls back.
        assertThat(pages).containsExactly(
            listOf("Book 1", "Book 2"),
            listOf("Book 3", "Book 4"),
            listOf("Book 5"),
        )
    }

    @Test
    fun `list returns no nextCursor when the last page is exactly full`() {
        saveBooks(4)

        val first = service.list(cursor = null, limit = 2)
        val second = service.list(cursor = first.nextCursor, limit = 2)

        assertThat(first.nextCursor).isEqualTo(first.items.last().id)
        assertThat(second.items).hasSize(2)
        assertThat(second.nextCursor).isNull()
    }

    @Test
    fun `list rejects a limit outside the allowed range`() {
        assertThatThrownBy { service.list(cursor = null, limit = 0) }
            .isInstanceOf(ValidationException::class.java)
        assertThatThrownBy { service.list(cursor = null, limit = 101) }
            .isInstanceOf(ValidationException::class.java)
    }

    private fun saveBooks(count: Int) {
        repository.saveAll(
            (1..count).map { i ->
                BookEntity(title = "Book $i", author = "Author $i", status = BookStatus.TO_READ)
            }
        )
    }
}
