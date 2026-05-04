package com.example

import com.example.models.Book
import com.example.models.ErrorResponse
import io.ktor.client.request.delete
import io.ktor.client.request.get
import io.ktor.client.request.post
import io.ktor.client.request.put
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.http.contentType
import io.ktor.server.testing.testApplication
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse

class BookRoutesTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun `crud flow works for books`() = testApplication {
        application {
            module()
        }

        val createResponse = client.post("/books") {
            contentType(ContentType.Application.Json)
            setBody(
                """
                {
                  "title": "Clean Code",
                  "author": "Robert C. Martin",
                  "year": 2008,
                  "genre": "Programming",
                  "available": true
                }
                """.trimIndent()
            )
        }

        assertEquals(HttpStatusCode.Created, createResponse.status)
        assertEquals("/books/1", createResponse.headers[HttpHeaders.Location])

        val createdBook = json.decodeFromString<Book>(createResponse.bodyAsText())
        assertEquals(1, createdBook.id)
        assertEquals("Clean Code", createdBook.title)
        assertEquals("Robert C. Martin", createdBook.author)
        assertEquals(2008, createdBook.year)
        assertEquals("Programming", createdBook.genre)
        assertEquals(true, createdBook.available)

        val getResponse = client.get("/books/1")
        assertEquals(HttpStatusCode.OK, getResponse.status)
        assertEquals(createdBook, json.decodeFromString<Book>(getResponse.bodyAsText()))

        val updateResponse = client.put("/books/1") {
            contentType(ContentType.Application.Json)
            setBody(
                """
                {
                  "title": "Clean Architecture",
                  "author": "Robert C. Martin",
                  "year": 2017,
                  "genre": "Software Engineering",
                  "available": false
                }
                """.trimIndent()
            )
        }

        assertEquals(HttpStatusCode.OK, updateResponse.status)

        val updatedBook = json.decodeFromString<Book>(updateResponse.bodyAsText())
        assertEquals(1, updatedBook.id)
        assertEquals("Clean Architecture", updatedBook.title)
        assertFalse(updatedBook.available)

        val deleteResponse = client.delete("/books/1")
        assertEquals(HttpStatusCode.NoContent, deleteResponse.status)

        val notFoundResponse = client.get("/books/1")
        assertEquals(HttpStatusCode.NotFound, notFoundResponse.status)
    }

    @Test
    fun `invalid body returns bad request`() = testApplication {
        application {
            module()
        }

        val response = client.post("/books") {
            contentType(ContentType.Application.Json)
            setBody(
                """
                {
                  "title": " ",
                  "author": "Author",
                  "year": 2020,
                  "genre": "Drama",
                  "available": true
                }
                """.trimIndent()
            )
        }

        assertEquals(HttpStatusCode.BadRequest, response.status)
        val error = json.decodeFromString<ErrorResponse>(response.bodyAsText())
        assertEquals("Title must not be blank.", error.message)
    }

    @Test
    fun `invalid id returns bad request`() = testApplication {
        application {
            module()
        }

        val response = client.get("/books/not-a-number")

        assertEquals(HttpStatusCode.BadRequest, response.status)
        val error = json.decodeFromString<ErrorResponse>(response.bodyAsText())
        assertEquals("Path parameter 'id' must be a valid integer.", error.message)
    }
}
