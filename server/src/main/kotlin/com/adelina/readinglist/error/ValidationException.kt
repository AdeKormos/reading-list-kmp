package com.adelina.readinglist.error

class ValidationException(val fields: Map<String, String>) : RuntimeException("Validation failed: $fields")