package com.adelina.readinglist.model

import kotlin.test.Test
import kotlin.test.assertEquals

// Tests assert on which fields failed (the keys), not on the message text:
// keys are part of the API contract, messages are wording that may change.
// The keys are written as literals on purpose: if the validator renamed a key,
// these tests must fail, because every client would break.
class BookValidationTest {

    @Test
    fun `minimal valid request has no errors`() {
        val request = CreateBookRequest(title = "Dune", author = "Frank Herbert")

        assertEquals(emptyMap(), request.validate())
    }

    @Test
    fun `whitespace-only title is invalid`() {
        // "   " rather than "": only isBlank() catches this, isEmpty() would not.
        val request = CreateBookRequest(title = "   ", author = "Frank Herbert")

        assertEquals(setOf("title"), request.validate().keys)
    }

    @Test
    fun `whitespace-only author is invalid`() {
        val request = CreateBookRequest(title = "Dune", author = "   ")

        assertEquals(setOf("author"), request.validate().keys)
    }

    @Test
    fun `every invalid field is reported, not just the first`() {
        val request = CreateBookRequest(title = " ", author = " ")

        assertEquals(setOf("title", "author"), request.validate().keys)
    }

    @Test
    fun `title too long is invalid`() {
        val request = CreateBookRequest(
            title = "A".repeat(BookLimits.TITLE_MAX + 1),
            author = "Frank Herbert",
        )

        assertEquals(setOf("title"), request.validate().keys)
    }

    @Test
    fun `author too long is invalid`() {
        val request = CreateBookRequest(
            title = "Dune",
            author = "A".repeat(BookLimits.AUTHOR_MAX + 1),
        )

        assertEquals(setOf("author"), request.validate().keys)
    }

    @Test
    fun `notes too long is invalid`() {
        val request = CreateBookRequest(
            title = "Dune",
            author = "Frank Herbert",
            notes = "A".repeat(BookLimits.NOTES_MAX + 1),
        )

        assertEquals(setOf("notes"), request.validate().keys)
    }

    @Test
    fun `values exactly at the limits are valid`() {
        // Boundary test: catches a `>=` written where `>` was meant.
        val request = CreateBookRequest(
            title = "A".repeat(BookLimits.TITLE_MAX),
            author = "A".repeat(BookLimits.AUTHOR_MAX),
            notes = "A".repeat(BookLimits.NOTES_MAX),
        )

        assertEquals(emptyMap(), request.validate())
    }

    @Test
    fun `blank title that is also too long reports blank`() {
        // Regression test: with two separate `if`s, "too long" overwrote "blank".
        // This one checks the message on purpose, because the bug was about which message wins.
        val request = CreateBookRequest(
            title = " ".repeat(BookLimits.TITLE_MAX + 1),
            author = "Frank Herbert",
        )

        assertEquals(mapOf("title" to "must not be blank"), request.validate())
    }
}
