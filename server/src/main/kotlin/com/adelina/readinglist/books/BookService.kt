package com.adelina.readinglist.books

import com.adelina.readinglist.error.ValidationException
import com.adelina.readinglist.model.Book
import com.adelina.readinglist.model.BookLimits
import com.adelina.readinglist.model.BookPage
import com.adelina.readinglist.model.CreateBookRequest
import com.adelina.readinglist.model.validate
import org.springframework.data.domain.Limit
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class BookService(private val bookRepository: BookRepository) {

    @Transactional
    fun create(request: CreateBookRequest): Book {
        val errors = request.validate()
        if (errors.isNotEmpty()) {
            throw ValidationException(errors)
        }
        val saved = bookRepository.save(request.toEntity())
        return saved.toBook()
    }

    @Transactional(readOnly = true)
    fun get(id: Long): Book {
        val entity = bookRepository.findByIdOrNull(id)
        return entity?.toBook() ?: throw BookNotFoundException(id)
    }

    @Transactional(readOnly = true)
    fun list(cursor: Long?, limit: Int?): BookPage {
        val size = limit ?: BookLimits.DEFAULT_PAGE_SIZE
        if (size !in 1..BookLimits.MAX_PAGE_SIZE) {
            throw ValidationException(mapOf("limit" to "must be between 1 and ${BookLimits.MAX_PAGE_SIZE}"))
        }

        val rows = bookRepository.findByIdGreaterThanOrderByIdAsc(
            id = cursor ?: 0,
            limit = Limit.of(size + 1),
        )

        // We asked for one row more than the page size: if it came back, there is a next page.
        // That extra row is only a peek and is not returned.
        val hasMore = rows.size > size
        val items = rows.take(size).map { it.toBook() }

        return BookPage(
            items = items,
            // The cursor is the last item the client actually received, so the next page
            // (id > cursor) starts right after it and nothing is skipped.
            nextCursor = if (hasMore) items.last().id else null,
        )
    }
}