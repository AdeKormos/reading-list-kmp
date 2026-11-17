package com.adelina.readinglist

import android.app.Application
import com.adelina.readinglist.books.BookRepository
import com.adelina.readinglist.books.createBookRepository

class ReadingListApplication: Application() {

    companion object {
        private const val BASE_URL = "http://10.0.2.2:8080"
    }

    val repository: BookRepository by lazy {
        createBookRepository(BASE_URL)
    }
}