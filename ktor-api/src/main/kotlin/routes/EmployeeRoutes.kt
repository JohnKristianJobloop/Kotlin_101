package routes

import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import models.*
import repository.EmployeeRepository

fun Route.employeeRoutes() {
    route("/employees") {

        // GET /employees
        // GET /employees?department=Engineering  — optional filter via null-safe query param
        get {
            val department = call.request.queryParameters["department"]
            call.respond(EmployeeRepository.getAll(department))
        }

        // GET /employees/stats  — groupBy + map pipeline exposed as an endpoint
        get("/stats") {
            call.respond(EmployeeRepository.stats())
        }

        // GET /employees/{id}
        get("/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()
                ?: return@get call.respond(HttpStatusCode.BadRequest, ErrorResponse("id must be an integer"))

            // Exhaustive when on sealed ApiResult — compiler rejects a missing branch
            when (val result = EmployeeRepository.getById(id)) {
                is ApiResult.Success  -> call.respond(result.data)
                is ApiResult.NotFound -> call.respond(HttpStatusCode.NotFound, ErrorResponse(result.message))
                is ApiResult.Error    -> call.respond(HttpStatusCode.InternalServerError, ErrorResponse(result.message))
            }
        }

        // POST /employees
        post {
            val request = call.receive<CreateEmployeeRequest>()
            when (val result = EmployeeRepository.create(request)) {
                is ApiResult.Success  -> call.respond(HttpStatusCode.Created, result.data)
                is ApiResult.Error    -> call.respond(HttpStatusCode.BadRequest, ErrorResponse(result.message))
                is ApiResult.NotFound -> call.respond(HttpStatusCode.NotFound, ErrorResponse(result.message))
            }
        }

        // PUT /employees/{id}  — partial update using data class .copy()
        put("/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()
                ?: return@put call.respond(HttpStatusCode.BadRequest, ErrorResponse("id must be an integer"))
            val request = call.receive<UpdateEmployeeRequest>()
            when (val result = EmployeeRepository.update(id, request)) {
                is ApiResult.Success  -> call.respond(result.data)
                is ApiResult.NotFound -> call.respond(HttpStatusCode.NotFound, ErrorResponse(result.message))
                is ApiResult.Error    -> call.respond(HttpStatusCode.BadRequest, ErrorResponse(result.message))
            }
        }

        // DELETE /employees/{id}
        delete("/{id}") {
            val id = call.parameters["id"]?.toIntOrNull()
                ?: return@delete call.respond(HttpStatusCode.BadRequest, ErrorResponse("id must be an integer"))
            when (val result = EmployeeRepository.delete(id)) {
                is ApiResult.Success  -> call.respond(HttpStatusCode.NoContent)
                is ApiResult.NotFound -> call.respond(HttpStatusCode.NotFound, ErrorResponse(result.message))
                is ApiResult.Error    -> call.respond(HttpStatusCode.InternalServerError, ErrorResponse(result.message))
            }
        }
    }
}
