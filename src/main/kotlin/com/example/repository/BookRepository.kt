package com.example.repository

import com.example.models.Book
import com.example.models.BookRequest
import java.util.concurrent.ConcurrentHashMap
import java.util.concurrent.atomic.AtomicInteger

class BookRepository {
    private val books = ConcurrentHashMap<Int, Book>()
    private val nextId = AtomicInteger(1)

    fun getAll(): List<Book> = books.values.sortedBy(Book::id)

    fun getById(id: Int): Book? = books[id]

    fun create(request: BookRequest): Book {
        val id = nextId.getAndIncrement()
        val book = request.toBook(id)
        books[id] = book
        return book
    }

    fun update(id: Int, request: BookRequest): Book? =
        books.computeIfPresent(id) { _, _ -> request.toBook(id) }

    fun delete(id: Int): Boolean = books.remove(id) != null

    private fun BookRequest.toBook(id: Int): Book =
        Book(
            id = id,
            title = title.trim(),
            author = author.trim(),
            year = year,
            genre = genre.trim(),
            available = available
        )
}
