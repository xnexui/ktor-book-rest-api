package com.example.routes

import com.example.models.CategoryRequest
import com.example.models.TaskRequest
import com.example.models.validate
import com.example.validation.ValidationException
import io.ktor.server.application.ApplicationCall
import io.ktor.server.plugins.ContentTransformationException
import io.ktor.server.request.receive

private const val INVALID_BODY_MESSAGE =
    "Request body is missing required fields, has invalid types, or contains malformed JSON."

suspend fun ApplicationCall.receiveCategoryRequest(): CategoryRequest {
    val request = try {
        receive<CategoryRequest>()
    } catch (_: ContentTransformationException) {
        throw ValidationException(INVALID_BODY_MESSAGE)
    }

    request.validate()
    return request
}

suspend fun ApplicationCall.receiveTaskRequest(): TaskRequest {
    val request = try {
        receive<TaskRequest>()
    } catch (_: ContentTransformationException) {
        throw ValidationException(INVALID_BODY_MESSAGE)
    }

    request.validate()
    return request
}

fun ApplicationCall.requirePositiveId(parameterName: String = "id"): Int {
    val id = parameters[parameterName]?.toIntOrNull()
        ?: throw ValidationException("Path parameter '$parameterName' must be a valid integer.")

    if (id <= 0) {
        throw ValidationException("Path parameter '$parameterName' must be greater than 0.")
    }

    return id
}

fun ApplicationCall.optionalPositiveQueryParameter(parameterName: String): Int? {
    val rawValue = request.queryParameters[parameterName] ?: return null
    val value = rawValue.toIntOrNull()
        ?: throw ValidationException("Query parameter '$parameterName' must be a valid integer.")

    if (value <= 0) {
        throw ValidationException("Query parameter '$parameterName' must be greater than 0.")
    }

    return value
}
