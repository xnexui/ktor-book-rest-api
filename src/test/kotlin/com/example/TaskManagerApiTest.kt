package com.example

import com.example.models.Category
import com.example.models.ErrorResponse
import com.example.models.Task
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
import io.ktor.server.config.MapApplicationConfig
import io.ktor.server.testing.testApplication
import java.nio.file.Files
import kotlinx.serialization.json.Json
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class TaskManagerApiTest {
    private val json = Json { ignoreUnknownKeys = true }

    @Test
    fun `seed data and related endpoints work`() {
        val dbUrl = createTestDatabaseUrl()

        testApplication {
            environment {
                config = testConfig(dbUrl)
            }

            application {
                module()
            }

            val categoriesResponse = client.get("/api/categories")
            assertEquals(HttpStatusCode.OK, categoriesResponse.status)

            val categories = json.decodeFromString<List<Category>>(categoriesResponse.bodyAsText())
            assertEquals(5, categories.size)

            val categoryTasksResponse = client.get("/api/categories/1/tasks")
            assertEquals(HttpStatusCode.OK, categoryTasksResponse.status)
            val categoryTasks = json.decodeFromString<List<Task>>(categoryTasksResponse.bodyAsText())
            assertEquals(2, categoryTasks.size)
            assertTrue(categoryTasks.all { it.categoryId == 1 })

            val filteredTasksResponse = client.get("/api/tasks?categoryId=1")
            assertEquals(HttpStatusCode.OK, filteredTasksResponse.status)
            val filteredTasks = json.decodeFromString<List<Task>>(filteredTasksResponse.bodyAsText())
            assertEquals(categoryTasks, filteredTasks)
        }
    }

    @Test
    fun `task crud works with file-backed database persistence`() {
        val dbUrl = createTestDatabaseUrl()
        var createdTaskId = 0

        testApplication {
            environment {
                config = testConfig(dbUrl)
            }

            application {
                module()
            }

            val createResponse = client.post("/api/tasks") {
                contentType(ContentType.Application.Json)
                setBody(
                    """
                    {
                      "title": "Ship Ktor API",
                      "description": "Release the service with database persistence.",
                      "completed": false,
                      "categoryId": 1
                    }
                    """.trimIndent()
                )
            }

            assertEquals(HttpStatusCode.Created, createResponse.status)

            val createdTask = json.decodeFromString<Task>(createResponse.bodyAsText())
            createdTaskId = createdTask.id
            assertEquals("/api/tasks/$createdTaskId", createResponse.headers[HttpHeaders.Location])

            val updateResponse = client.put("/api/tasks/$createdTaskId") {
                contentType(ContentType.Application.Json)
                setBody(
                    """
                    {
                      "title": "Ship Ktor API",
                      "description": "Release is complete.",
                      "completed": true,
                      "categoryId": 1
                    }
                    """.trimIndent()
                )
            }

            assertEquals(HttpStatusCode.OK, updateResponse.status)
            val updatedTask = json.decodeFromString<Task>(updateResponse.bodyAsText())
            assertTrue(updatedTask.completed)
        }

        testApplication {
            environment {
                config = testConfig(dbUrl)
            }

            application {
                module()
            }

            val persistedTaskResponse = client.get("/api/tasks/$createdTaskId")
            assertEquals(HttpStatusCode.OK, persistedTaskResponse.status)
            val persistedTask = json.decodeFromString<Task>(persistedTaskResponse.bodyAsText())
            assertTrue(persistedTask.completed)

            val deleteResponse = client.delete("/api/tasks/$createdTaskId")
            assertEquals(HttpStatusCode.NoContent, deleteResponse.status)

            val notFoundResponse = client.get("/api/tasks/$createdTaskId")
            assertEquals(HttpStatusCode.NotFound, notFoundResponse.status)
        }
    }

    @Test
    fun `constraint violations return conflict responses`() {
        val dbUrl = createTestDatabaseUrl()

        testApplication {
            environment {
                config = testConfig(dbUrl)
            }

            application {
                module()
            }

            val duplicateCategoryResponse = client.post("/api/categories") {
                contentType(ContentType.Application.Json)
                setBody(
                    """
                    {
                      "name": "Backend",
                      "description": "Duplicate seeded category."
                    }
                    """.trimIndent()
                )
            }

            assertEquals(HttpStatusCode.Conflict, duplicateCategoryResponse.status)
            val duplicateError = json.decodeFromString<ErrorResponse>(duplicateCategoryResponse.bodyAsText())
            assertEquals("The request conflicts with an existing record.", duplicateError.message)

            val deleteCategoryResponse = client.delete("/api/categories/1")
            assertEquals(HttpStatusCode.Conflict, deleteCategoryResponse.status)
            val relationError = json.decodeFromString<ErrorResponse>(deleteCategoryResponse.bodyAsText())
            assertEquals("The request violates a relationship constraint.", relationError.message)
        }
    }

    @Test
    fun `validation errors return bad request`() {
        val dbUrl = createTestDatabaseUrl()

        testApplication {
            environment {
                config = testConfig(dbUrl)
            }

            application {
                module()
            }

            val invalidTaskResponse = client.post("/api/tasks") {
                contentType(ContentType.Application.Json)
                setBody(
                    """
                    {
                      "title": " ",
                      "description": "Invalid task.",
                      "completed": false,
                      "categoryId": 1
                    }
                    """.trimIndent()
                )
            }

            assertEquals(HttpStatusCode.BadRequest, invalidTaskResponse.status)
            val validationError = json.decodeFromString<ErrorResponse>(invalidTaskResponse.bodyAsText())
            assertEquals("Task title must not be blank.", validationError.message)

            val invalidQueryResponse = client.get("/api/tasks?categoryId=abc")
            assertEquals(HttpStatusCode.BadRequest, invalidQueryResponse.status)
            val queryError = json.decodeFromString<ErrorResponse>(invalidQueryResponse.bodyAsText())
            assertEquals("Query parameter 'categoryId' must be a valid integer.", queryError.message)
        }
    }

    private fun testConfig(dbUrl: String) = MapApplicationConfig(
        "database.driverClassName" to "org.h2.Driver",
        "database.jdbcUrl" to dbUrl,
        "database.username" to "sa",
        "database.password" to "",
        "database.maximumPoolSize" to "4"
    )

    private fun createTestDatabaseUrl(): String {
        val directory = Files.createTempDirectory("ktor-task-manager-test")
        val databasePath = directory.resolve("task-manager").toAbsolutePath().toString().replace("\\", "/")
        return "jdbc:h2:file:$databasePath;MODE=PostgreSQL;DATABASE_TO_LOWER=TRUE;DB_CLOSE_DELAY=-1"
    }
}
