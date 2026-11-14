package com.adelina.readinglist.books

class BookNotFoundException(bookId: Long): RuntimeException("Could not find book with id $bookId")