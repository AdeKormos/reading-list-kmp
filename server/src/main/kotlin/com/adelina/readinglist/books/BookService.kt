package com.adelina.readinglist.books

import com.adelina.readinglist.error.ValidationException
import com.adelina.readinglist.model.Book
import com.adelina.readinglist.model.CreateBookRequest
import com.adelina.readinglist.model.validate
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
}