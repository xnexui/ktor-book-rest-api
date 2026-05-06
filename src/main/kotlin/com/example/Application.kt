package com.example

import com.example.plugins.configureDatabases
import com.example.plugins.configureMonitoring
import com.example.plugins.configureRouting
import com.example.plugins.configureSerialization
import com.example.plugins.configureStatusPages
import com.example.repository.ExposedCategoryRepository
import com.example.repository.ExposedTaskRepository
import io.ktor.server.application.Application

fun Application.module() {
    configureDatabases()
    configureMonitoring()
    configureSerialization()
    configureStatusPages()

    val categoryRepository = ExposedCategoryRepository()
    val taskRepository = ExposedTaskRepository()

    configureRouting(categoryRepository, taskRepository)
}
