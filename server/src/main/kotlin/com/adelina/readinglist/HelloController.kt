package com.adelina.readinglist

import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

// Temporary: proves Spring runs and can call code from the shared `core` module.
// Will be replaced by the books controller.
@RestController
class HelloController {

    @GetMapping("/")
    fun hello(): String = sayHello("Spring")
}
