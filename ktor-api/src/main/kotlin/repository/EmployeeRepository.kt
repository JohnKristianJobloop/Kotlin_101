package repository

import extensions.isValidEmail
import extensions.isValidName
import models.ApiResult
import models.CreateEmployeeRequest
import models.DepartmentStats
import models.Employee
import models.UpdateEmployeeRequest

// object singleton — one instance, shared across all requests.
// Mirrors AppConfig / DatabaseConnection from the companion-and-objects module.
object EmployeeRepository {

    private val employees = mutableListOf(
        Employee(1, "Alice",  "Engineering", 95000,  "alice@company.com"),
        Employee(2, "Bob",    "Marketing",   72000,  "bob@company.com"),
        Employee(3, "Carol",  "Engineering", 105000),
        Employee(4, "Dave",   "Marketing",   68000,  "dave@company.com"),
        Employee(5, "Eve",    "Engineering", 88000,  "eve@company.com"),
        Employee(6, "Frank",  "HR",          65000,  "frank@company.com"),
        Employee(7, "Grace",  "HR",          71000)
    )
    private var nextId = 8

    // --- filter: optional department query param narrows the list ---
    fun getAll(department: String? = null): List<Employee> =
        if (department == null) employees.toList()
        else employees.filter { it.department.equals(department, ignoreCase = true) }

    fun getById(id: Int): ApiResult<Employee> =
        employees.find { it.id == id }
            ?.let { ApiResult.Success(it) }
            ?: ApiResult.NotFound("Employee $id not found")

    fun create(request: CreateEmployeeRequest): ApiResult<Employee> {
        // Extension functions for validation
        if (!request.name.isValidName()) return ApiResult.Error("Name must be at least 2 characters")
        if (request.email != null && !request.email.isValidEmail()) return ApiResult.Error("Invalid email address")

        val employee = Employee.create(nextId++, request)
        employees.add(employee)
        return ApiResult.Success(employee)
    }

    fun update(id: Int, request: UpdateEmployeeRequest): ApiResult<Employee> {
        val index = employees.indexOfFirst { it.id == id }
        if (index == -1) return ApiResult.NotFound("Employee $id not found")
        if (request.email != null && !request.email.isValidEmail()) return ApiResult.Error("Invalid email address")

        val existing = employees[index]
        // data class .copy() + Elvis: only overwrite the fields the caller sent
        val updated = existing.copy(
            name       = request.name       ?: existing.name,
            department = request.department ?: existing.department,
            salary     = request.salary     ?: existing.salary,
            email      = request.email      ?: existing.email
        )
        employees[index] = updated
        return ApiResult.Success(updated)
    }

    fun delete(id: Int): ApiResult<Unit> {
        val removed = employees.removeIf { it.id == id }
        return if (removed) ApiResult.Success(Unit) else ApiResult.NotFound("Employee $id not found")
    }

    // --- groupBy + map + average: functional collection pipeline ---
    fun stats(): List<DepartmentStats> =
        employees
            .groupBy { it.department }
            .map { (dept, people) ->
                DepartmentStats(
                    department     = dept,
                    employeeCount  = people.size,
                    averageSalary  = people.map { it.salary }.average(),
                    topEarner      = people.maxBy { it.salary }.name
                )
            }
            .sortedBy { it.department }
}
