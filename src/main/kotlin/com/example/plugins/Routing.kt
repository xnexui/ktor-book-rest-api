package com.example.plugins

import com.example.repository.CategoryRepository
import com.example.repository.TaskRepository
import com.example.routes.categoryRoutes
import com.example.routes.taskRoutes
import io.ktor.server.application.Application
import io.ktor.server.routing.route
import io.ktor.server.routing.routing

fun Application.configureRouting(
    categoryRepository: CategoryRepository,
    taskRepository: TaskRepository
) {
    routing {
        route("/api") {
            categoryRoutes(categoryRepository, taskRepository)
            taskRoutes(taskRepository)
        }
    }
}
