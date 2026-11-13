package com.adelina.readinglist

import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.get

@WebMvcTest(HelloController::class)
class HelloControllerTest(@Autowired private val mockMvc: MockMvc) {

    @Test
    fun `root returns greeting from core module`() {
        mockMvc.get("/").andExpect {
            status { isOk() }
            content { string("Hello, Spring!") }
        }
    }
}
