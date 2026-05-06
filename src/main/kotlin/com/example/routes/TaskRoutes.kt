package com.example.routes

import com.example.repository.TaskRepository
import com.example.validation.NotFoundException
import io.ktor.http.HttpHeaders
import io.ktor.http.HttpStatusCode
import io.ktor.server.application.call
import io.ktor.server.response.header
import io.ktor.server.response.respond
import io.ktor.server.routing.Route
import io.ktor.server.routing.delete
import io.ktor.server.routing.get
import io.ktor.server.routing.post
import io.ktor.server.routing.put
import io.ktor.server.routing.route

fun Route.taskRoutes(taskRepository: TaskRepository) {
    route("/tasks") {
        get {
            val categoryId = call.optionalPositiveQueryParameter("categoryId")
            call.respond(taskRepository.getAll(categoryId))
        }

        get("/{id}") {
            val id = call.requirePositiveId()
            val task = taskRepository.getById(id)
                ?: throw NotFoundException("Task with id=$id was not found.")

            call.respond(task)
        }

        post {
            val request = call.receiveTaskRequest()
            val createdTask = taskRepository.create(request)
            call.response.header(HttpHeaders.Location, "/api/tasks/${createdTask.id}")
            call.respond(HttpStatusCode.Created, createdTask)
        }

        put("/{id}") {
            val id = call.requirePositiveId()
            val request = call.receiveTaskRequest()
            val updatedTask = taskRepository.update(id, request)
                ?: throw NotFoundException("Task with id=$id was not found.")

            call.respond(updatedTask)
        }

        delete("/{id}") {
            val id = call.requirePositiveId()
            val deleted = taskRepository.delete(id)
            if (!deleted) {
                throw NotFoundException("Task with id=$id was not found.")
            }

            call.respond(HttpStatusCode.NoContent)
        }
    }
}
