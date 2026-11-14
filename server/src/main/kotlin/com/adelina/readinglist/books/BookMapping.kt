package com.adelina.readinglist.books

import com.adelina.readinglist.model.Book
import com.adelina.readinglist.model.CreateBookRequest

fun BookEntity.toBook(): Book {
    val bookId = requireNotNull(id) { "BookEntity has no id; was it saved?" }
    return Book(
        id = bookId,
        title = title,
        author = author,
        status = status,
        notes = notes
    )
}

fun CreateBookRequest.toEntity(): BookEntity {
    return BookEntity(
        title = title,
        author = author,
        status = status,
        notes = notes
    )
}