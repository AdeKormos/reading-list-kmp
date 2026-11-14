package com.adelina.readinglist.books

import com.adelina.readinglist.model.Book
import com.adelina.readinglist.model.BookPage
import com.adelina.readinglist.model.CreateBookRequest
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/books")
class BookController(private val service: BookService) {

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(
        @RequestBody
        request: CreateBookRequest
    ): Book {
        return service.create(request)
    }

    @GetMapping("/{id}")
    fun get(
        @PathVariable
        id: Long
    ): Book {
        return service.get(id)
    }

    @GetMapping
    fun list(@RequestParam cursor: Long?, @RequestParam limit: Int?): BookPage {
        return service.list(cursor, limit)
    }
}