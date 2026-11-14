package com.adelina.readinglist.model

fun CreateBookRequest.validate(): Map<String, String> = buildMap {
    // `else if`: one message per field. A title of 300 spaces is blank *and* too long;
    // "must not be blank" is the useful message, so it must not be overwritten.
    if (title.isBlank()) {
        put("title", "must not be blank")
    } else if (title.length > BookLimits.TITLE_MAX) {
        put("title", "must not be longer than ${BookLimits.TITLE_MAX} characters")
    }

    if (author.isBlank()) {
        put("author", "must not be blank")
    } else if (author.length > BookLimits.AUTHOR_MAX) {
        put("author", "must not be longer than ${BookLimits.AUTHOR_MAX} characters")
    }

    if (notes != null && notes.length > BookLimits.NOTES_MAX) {
        put("notes", "must not be longer than ${BookLimits.NOTES_MAX} characters")
    }
}