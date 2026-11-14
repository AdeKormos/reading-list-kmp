package com.adelina.readinglist.books

import com.adelina.readinglist.model.Book
import com.adelina.readinglist.model.CreateBookRequest
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class BookService(private val bookRepository: BookRepository) {

    @Transactional
    fun create(request: CreateBookRequest): Book {
        val saved = bookRepository.save(request.toEntity())
        return saved.toBook()
    }

    @Transactional(readOnly = true)
    fun get(id: Long): Book {
        val entity = bookRepository.findByIdOrNull(id)
        return entity?.toBook() ?: throw BookNotFoundException(id)
    }
}