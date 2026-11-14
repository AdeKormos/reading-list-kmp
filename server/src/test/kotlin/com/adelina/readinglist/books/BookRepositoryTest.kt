package com.adelina.readinglist.books

import com.adelina.readinglist.model.BookStatus
import jakarta.persistence.EntityManager
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNotSame
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest
import org.springframework.data.repository.findByIdOrNull

// Starts only the JPA layer with an in-memory H2 database: no web server, no controllers.
// Each test runs in a transaction that is rolled back at the end, so tests don't affect each other.
@DataJpaTest
class BookRepositoryTest(
    @Autowired private val repository: BookRepository,
    @Autowired private val entityManager: EntityManager,
) {

    @Test
    fun `saved book gets an id and can be read back from the database`() {
        val saved = repository.save(
            BookEntity(title = "Dune", author = "Frank Herbert", status = BookStatus.READING)
        )

        assertNotNull(saved.id, "the database should assign an id on insert")

        // Without these two lines, findById would return the same object from Hibernate's
        // in-memory cache, and the test would never actually read from the database.
        entityManager.flush()
        entityManager.clear()

        val loaded = repository.findByIdOrNull(saved.id!!)

        assertNotNull(loaded)
        assertNotSame(saved, loaded, "should be a fresh object loaded from the database")
        assertEquals("Dune", loaded!!.title)
        assertEquals("Frank Herbert", loaded.author)
        assertEquals(BookStatus.READING, loaded.status)
        assertEquals(null, loaded.notes)
    }
}
