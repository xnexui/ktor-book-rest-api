package com.example

import com.example.plugins.configureMonitoring
import com.example.plugins.configureSerialization
import com.example.plugins.configureStatusPages
import com.example.repository.BookRepository
import com.example.routes.bookRoutes
import io.ktor.server.application.Application
import io.ktor.server.routing.routing

fun Application.module() {
    configureMonitoring()
    configureSerialization()
    configureStatusPages()

    val bookRepository = BookRepository()

    routing {
        bookRoutes(bookRepository)
    }
}
