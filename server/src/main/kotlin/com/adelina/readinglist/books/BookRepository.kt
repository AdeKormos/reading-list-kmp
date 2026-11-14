package com.adelina.readinglist.books

import org.springframework.data.domain.Limit
import org.springframework.data.jpa.repository.JpaRepository

interface BookRepository: JpaRepository<BookEntity, Long> {

    fun findByIdGreaterThanOrderByIdAsc(id: Long, limit: Limit): List<BookEntity>
}