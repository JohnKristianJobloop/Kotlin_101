package models

import kotlinx.serialization.Serializable

// --- Data classes: auto toString, equals, hashCode, copy, destructuring ---

@Serializable
data class Employee(
    val id: Int,
    val name: String,
    val department: String,
    val salary: Int,
    val email: String? = null       // nullable — not every employee has one on file
) {
    // companion object as a named factory — mirrors the companion-and-objects module
    companion object {
        fun create(id: Int, request: CreateEmployeeRequest) = Employee(
            id = id,
            name = request.name,
            department = request.department,
            salary = request.salary,
            email = request.email
        )
    }
}

@Serializable
data class CreateEmployeeRequest(
    val name: String,
    val department: String,
    val salary: Int,
    val email: String? = null
)

// All fields nullable so callers only send what they want to change.
// The repository uses .copy() to apply only the non-null ones.
@Serializable
data class UpdateEmployeeRequest(
    val name: String? = null,
    val department: String? = null,
    val salary: Int? = null,
    val email: String? = null
)

@Serializable
data class DepartmentStats(
    val department: String,
    val employeeCount: Int,
    val averageSalary: Double,
    val topEarner: String
)

@Serializable
data class ErrorResponse(val error: String)
