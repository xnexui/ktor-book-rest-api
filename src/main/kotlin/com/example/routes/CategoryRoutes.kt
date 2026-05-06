package com.example.routes

import com.example.repository.CategoryRepository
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

fun Route.categoryRoutes(
    categoryRepository: CategoryRepository,
    taskRepository: TaskRepository
) {
    route("/categories") {
        get {
            call.respond(categoryRepository.getAll())
        }

        get("/{id}") {
            val id = call.requirePositiveId()
            val category = categoryRepository.getById(id)
                ?: throw NotFoundException("Category with id=$id was not found.")

            call.respond(category)
        }

        get("/{id}/tasks") {
            val id = call.requirePositiveId()
            categoryRepository.getById(id)
                ?: throw NotFoundException("Category with id=$id was not found.")

            call.respond(taskRepository.getByCategoryId(id))
        }

        post {
            val request = call.receiveCategoryRequest()
            val createdCategory = categoryRepository.create(request)
            call.response.header(HttpHeaders.Location, "/api/categories/${createdCategory.id}")
            call.respond(HttpStatusCode.Created, createdCategory)
        }

        put("/{id}") {
            val id = call.requirePositiveId()
            val request = call.receiveCategoryRequest()
            val updatedCategory = categoryRepository.update(id, request)
                ?: throw NotFoundException("Category with id=$id was not found.")

            call.respond(updatedCategory)
        }

        delete("/{id}") {
            val id = call.requirePositiveId()
            val deleted = categoryRepository.delete(id)
            if (!deleted) {
                throw NotFoundException("Category with id=$id was not found.")
            }

            call.respond(HttpStatusCode.NoContent)
        }
    }
}
