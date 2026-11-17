package com.adelina.readinglist.books

import com.adelina.readinglist.network.BookApi
import com.adelina.readinglist.network.createHttpClient

// Entry point for the apps. They get a ready-made repository and never see
// the HTTP client: Ktor stays an implementation detail of this module.
// Each call creates a new HttpClient, so call it once per app (composition root).
fun createBookRepository(baseUrl: String): BookRepository =
    BookRepository(BookApi(createHttpClient(), baseUrl))
