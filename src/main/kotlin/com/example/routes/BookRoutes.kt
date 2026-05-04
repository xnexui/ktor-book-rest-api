package com.example.routes

import com.example.models.BookRequest
import com.example.models.validate
import com.example.repository.BookRepository
import com.example.validation.NotFoundException
import com.example.validation.ValidationException
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.ApplicationCall
import io.ktor.server.application.call
import io.ktor.server.plugins.ContentTransformationException
import io.ktor.server.request.receive
import io.ktor.server.response.header
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route

fun Route.bookRoutes(repository: BookRepository) {
    route("/books") {
        get {
            call.respond(repository.getAll())
        }

        get("/{id}") {
            val id = call.requirePositiveId()
            val book = repository.getById(id) ?: throw NotFoundException("Book with id=$id was not found.")
            call.respond(book)
        }

        post {
            val request = call.receiveBookRequest()
            val createdBook = repository.create(request)
            call.response.header(HttpHeaders.Location, "/books/${createdBook.id}")
            call.respond(HttpStatusCode.Created, createdBook)
        }

        put("/{id}") {
            val id = call.requirePositiveId()
            val request = call.receiveBookRequest()
            val updatedBook = repository.update(id, request)
                ?: throw NotFoundException("Book with id=$id was not found.")

            call.respond(updatedBook)
        }

        delete("/{id}") {
            val id = call.requirePositiveId()
            val deleted = repository.delete(id)
            if (!deleted) {
                throw NotFoundException("Book with id=$id was not found.")
            }

            call.respond(HttpStatusCode.NoContent)
        }
    }
}

private suspend fun ApplicationCall.receiveBookRequest(): BookRequest {
    val request = try {
        receive<BookRequest>()
    } catch (_: ContentTransformationException) {
        throw ValidationException(
            "Request body is missing required fields, has invalid types, or contains malformed JSON."
        )
    }

    request.validate()
    return request
}

private fun ApplicationCall.requirePositiveId(): Int {
    val id = parameters["id"]?.toIntOrNull()
        ?: throw ValidationException("Path parameter 'id' must be a valid integer.")

    if (id <= 0) {
        throw ValidationException("Path parameter 'id' must be greater than 0.")
    }

    return id
}
