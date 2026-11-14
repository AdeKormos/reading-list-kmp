package com.adelina.readinglist.error

import com.adelina.readinglist.books.BookNotFoundException
import com.adelina.readinglist.model.ErrorResponse
import org.springframework.http.HttpStatus
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.method.annotation.MethodArgumentTypeMismatchException

@RestControllerAdvice
class ApiExceptionHandler {

    @ExceptionHandler(BookNotFoundException::class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    fun handleNotFound(): ErrorResponse = ErrorResponse(error = "not_found")

    @ExceptionHandler(ValidationException::class)
    @ResponseStatus(HttpStatus.UNPROCESSABLE_CONTENT)
    fun handleValidation(exception: ValidationException): ErrorResponse =
        ErrorResponse(error = "validation_failed", fields = exception.fields)

    @ExceptionHandler(HttpMessageNotReadableException::class, MethodArgumentTypeMismatchException::class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    fun handleMalformed(): ErrorResponse = ErrorResponse(error = "malformed_request")
}