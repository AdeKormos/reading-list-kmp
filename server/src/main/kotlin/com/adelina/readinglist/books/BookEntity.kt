package com.adelina.readinglist.books

import com.adelina.readinglist.model.BookLimits
import com.adelina.readinglist.model.BookStatus
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table

@Entity
@Table(name = "books")
class BookEntity(

    @Column(nullable = false, length = BookLimits.TITLE_MAX)
    var title: String,

    @Column(nullable = false, length = BookLimits.AUTHOR_MAX)
    var author: String,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: BookStatus,

    @Column(length = BookLimits.NOTES_MAX)
    var notes: String? = null,

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    var id: Long? = null
)