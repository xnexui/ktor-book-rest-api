package com.example.models

import com.example.validation.ValidationException
import kotlinx.serialization.Serializable
import java.time.Year

@Serializable
data class Book(
    val id: Int,
    val title: String,
    val author: String,
    val year: Int,
    val genre: String,
    val available: Boolean
)

@Serializable
data class BookRequest(
    val title: String,
    val author: String,
    val year: Int,
    val genre: String,
    val available: Boolean
)

@Serializable
data class ErrorResponse(
    val message: String
)

fun BookRequest.validate() {
    if (title.isBlank()) {
        throw ValidationException("Title must not be blank.")
    }
    if (author.isBlank()) {
        throw ValidationException("Author must not be blank.")
    }
    if (genre.isBlank()) {
        throw ValidationException("Genre must not be blank.")
    }

    val currentYear = Year.now().value
    if (year !in 1450..currentYear) {
        throw ValidationException("Year must be between 1450 and $currentYear.")
    }
}

