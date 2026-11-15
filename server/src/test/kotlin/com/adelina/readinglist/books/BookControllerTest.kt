package com.adelina.readinglist.books

import com.adelina.readinglist.error.ValidationException
import com.adelina.readinglist.model.Book
import com.adelina.readinglist.model.BookStatus
import com.adelina.readinglist.model.CreateBookRequest
import org.junit.jupiter.api.Test
import org.mockito.BDDMockito.given
import org.mockito.Mockito.verifyNoInteractions
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.http.MediaType
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.post

@WebMvcTest(BookController::class)
class BookControllerTest(
    @Autowired
    private val mockMvc: MockMvc
) {

    @MockitoBean
    private lateinit var service: BookService

    @Test
    fun `POST books returns 201 with the created book`() {
        // 1. Arrange: tell the mock what to return.
        //    This must be equal to what Jackson will build from the JSON below.
        //    It is, because CreateBookRequest is a data class (equals compares fields)
        //    and status falls back to its default, TO_READ, in both.
        val request = CreateBookRequest(title = "Dune", author = "Frank Herbert")
        val created = Book(
            id = 1,
            title = "Dune",
            author = "Frank Herbert",
            status = BookStatus.TO_READ,
        )
        given(service.create(request)).willReturn(created)

        // 2. Act: send a fake HTTP request. No real server, no network.
        mockMvc.post("/books") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"title":"Dune","author":"Frank Herbert"}"""
        }
            // 3. Assert: check the HTTP response, as a client would see it.
            .andExpect {
                status { isCreated() } // 201, from @ResponseStatus on the controller
                jsonPath("$.id") { value(1) } // "$" is the root of the JSON body
                jsonPath("$.title") { value("Dune") }
                jsonPath("$.status") { value("TO_READ") } // enums are sent as their name
            }
    }

    @Test
    fun `POST books with invalid fields returns 422 with field errors`() {
        val request = CreateBookRequest(title = "", author = "Frank Herbert")
        // The call to the mock goes *inside* given(...): "given this call, then throw".
        // The mock has no validation logic; we only check that the controller and
        // ApiExceptionHandler turn a ValidationException into the right response.
        given(service.create(request))
            .willThrow(ValidationException(mapOf("title" to "must not be blank")))

        mockMvc.post("/books") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"title":"","author":"Frank Herbert"}"""
        }.andExpect {
            status { isUnprocessableContent() }
            jsonPath("$.error") { value("validation_failed") }
            jsonPath("$.fields.title") { exists() }
        }
    }

    @Test
    fun `POST books with a missing required field returns 400 without calling the service`() {
        mockMvc.post("/books") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"author":"Frank Herbert"}"""
        }.andExpect {
            status { isBadRequest() }
            jsonPath("$.error") { value("malformed_request") }
        }

        // Jackson can't build a CreateBookRequest without a title, so the request
        // is rejected before the controller method (and the service) ever runs.
        verifyNoInteractions(service)
    }

}